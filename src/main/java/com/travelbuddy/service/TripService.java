package com.travelbuddy.service;

import com.travelbuddy.dto.CommonDtos.PageResponse;
import com.travelbuddy.dto.TripDtos.TripRequest;
import com.travelbuddy.dto.TripDtos.TripResponse;
import com.travelbuddy.dto.TripDtos.TripSearchCriteria;
import com.travelbuddy.entity.JoinRequest;
import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.NotificationType;
import com.travelbuddy.entity.enums.RequestStatus;
import com.travelbuddy.entity.enums.TripStatus;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.TripMapper;
import com.travelbuddy.repository.*;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.security.UserPrincipal;
import com.travelbuddy.service.CloudinaryService.UploadResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final SavedTripRepository savedTripRepository;
    private final BlockedUserRepository blockedUserRepository;
    private final TripMapper tripMapper;
    private final CloudinaryService cloudinaryService;
    private final NotificationService notificationService;

    // ---------- reading ----------

    @Transactional(readOnly = true)
    public PageResponse<TripResponse> search(TripSearchCriteria criteria, int page, int size) {
        Long viewerId = SecurityUtil.currentUserIdOrNull();
        Set<Long> hidden = hiddenHostIds(viewerId);
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), sortFor(criteria.sort()));
        Page<Trip> result = tripRepository.findAll(TripSpecifications.exploreTrips(criteria, hidden), pageable);
        return PageResponse.of(result, toResponses(result.getContent(), viewerId));
    }

    @Transactional(readOnly = true)
    public TripResponse getById(Long id) {
        Trip trip = find(id);
        Long viewerId = SecurityUtil.currentUserIdOrNull();
        boolean isHost = viewerId != null && trip.getHost().getId().equals(viewerId);
        boolean isAdmin = SecurityUtil.currentUser().map(UserPrincipal::isAdmin).orElse(false);
        if (trip.getStatus() != TripStatus.PUBLISHED && !isHost && !isAdmin) {
            throw ApiException.notFound("Trip not found");
        }
        if (viewerId != null && !isHost && !isAdmin
                && blockedUserRepository.isBlockedEitherWay(viewerId, trip.getHost().getId())) {
            throw ApiException.notFound("Trip not found");
        }
        return toResponse(trip, viewerId);
    }

    /** Trips created by the user (drafts included). */
    @Transactional(readOnly = true)
    public List<TripResponse> hostedBy(Long userId) {
        return toResponses(tripRepository.findByHostIdOrderByCreatedAtDesc(userId), userId);
    }

    /** Trips the user was accepted into. */
    @Transactional(readOnly = true)
    public List<TripResponse> joinedBy(Long userId) {
        List<Trip> trips = tripRepository.findJoinedTrips(userId, RequestStatus.ACCEPTED).stream()
                .filter(t -> t.getStatus() != TripStatus.CANCELLED).toList();
        return toResponses(trips, userId);
    }

    // ---------- writing ----------

    @Transactional
    public TripResponse create(TripRequest req, MultipartFile image, Long hostId) {
        User host = userRepository.findById(hostId).orElseThrow(() -> ApiException.unauthorized("Please sign in again"));
        boolean publish = req.publish() == null || req.publish();
        validateDates(req, true);

        Trip trip = new Trip();
        tripMapper.applyRequest(trip, req);
        trip.setHost(host);
        trip.setStatus(publish ? TripStatus.PUBLISHED : TripStatus.DRAFT);
        if (image != null && !image.isEmpty()) {
            UploadResult up = cloudinaryService.upload(image, "trips");
            trip.setImageUrl(up.url());
            trip.setImagePublicId(up.publicId());
        }
        tripRepository.save(trip);
        return toResponse(trip, hostId);
    }

    @Transactional
    public TripResponse update(Long id, TripRequest req, MultipartFile image, Long userId) {
        Trip trip = findManageable(id, userId);
        if (trip.getStatus() == TripStatus.CANCELLED) {
            throw ApiException.badRequest("A cancelled trip cannot be edited");
        }
        validateDates(req, false);
        int filled = 1 + (int) joinRequestRepository.countByTripIdAndStatus(id, RequestStatus.ACCEPTED);
        if (req.capacity() < filled) {
            throw ApiException.badRequest("Capacity cannot be lower than the " + filled + " travellers already in the group");
        }
        tripMapper.applyRequest(trip, req);
        if (Boolean.TRUE.equals(req.publish()) && trip.getStatus() == TripStatus.DRAFT) {
            trip.setStatus(TripStatus.PUBLISHED);
        }
        if (image != null && !image.isEmpty()) {
            UploadResult up = cloudinaryService.upload(image, "trips");
            String oldId = trip.getImagePublicId();
            trip.setImageUrl(up.url());
            trip.setImagePublicId(up.publicId());
            cloudinaryService.delete(oldId);
        }
        return toResponse(trip, userId);
    }

    /** Host actions: publish a draft, move back to draft, or cancel the trip. */
    @Transactional
    public TripResponse changeStatus(Long id, TripStatus newStatus, Long userId) {
        Trip trip = findManageable(id, userId);
        if (trip.getStatus() == newStatus) {
            return toResponse(trip, userId);
        }
        if (trip.getStatus() == TripStatus.CANCELLED) {
            throw ApiException.badRequest("A cancelled trip cannot be re-opened");
        }
        if (newStatus == TripStatus.PUBLISHED && trip.getEndDate().isBefore(LocalDate.now())) {
            throw ApiException.badRequest("This trip has already ended");
        }
        if (newStatus == TripStatus.DRAFT
                && joinRequestRepository.countByTripIdAndStatus(id, RequestStatus.ACCEPTED) > 0) {
            throw ApiException.badRequest("Trips with accepted travellers cannot go back to draft - cancel it instead");
        }
        trip.setStatus(newStatus);
        if (newStatus == TripStatus.CANCELLED) {
            notifyParticipants(trip, "The trip \"" + trip.getTitle() + "\" was cancelled by the host.");
        }
        return toResponse(trip, userId);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Trip trip = findManageable(id, userId);
        notifyParticipants(trip, "The trip \"" + trip.getTitle() + "\" was removed by the host.");
        String imageId = trip.getImagePublicId();
        tripRepository.delete(trip);   // join requests, saved entries and reviews are removed by cascade
        cloudinaryService.delete(imageId);
    }

    // ---------- shared helpers (also used by other services) ----------

    @Transactional(readOnly = true)
    public TripResponse toResponse(Trip trip, Long viewerId) {
        return toResponses(List.of(trip), viewerId).get(0);
    }

    /** Adds "spots filled", "saved by me" and "my request status" to each trip using 3 batch queries. */
    @Transactional(readOnly = true)
    public List<TripResponse> toResponses(List<Trip> trips, Long viewerId) {
        if (trips.isEmpty()) {
            return List.of();
        }
        List<Long> ids = trips.stream().map(Trip::getId).toList();
        Map<Long, Integer> accepted = new HashMap<>();
        for (Object[] row : joinRequestRepository.countAcceptedByTripIds(ids)) {
            accepted.put((Long) row[0], ((Number) row[1]).intValue());
        }
        Set<Long> saved = new HashSet<>();
        Map<Long, RequestStatus> mine = new HashMap<>();
        if (viewerId != null) {
            saved.addAll(savedTripRepository.findSavedTripIds(viewerId, ids));
            for (JoinRequest jr : joinRequestRepository.findByRequesterAndTrips(viewerId, ids)) {
                mine.put(jr.getTrip().getId(), jr.getStatus());
            }
        }
        return trips.stream()
                .map(t -> tripMapper.toResponse(t, 1 + accepted.getOrDefault(t.getId(), 0),
                        saved.contains(t.getId()), mine.get(t.getId())))
                .toList();
    }

    private Set<Long> hiddenHostIds(Long viewerId) {
        Set<Long> hidden = new HashSet<>();
        if (viewerId != null) {
            hidden.addAll(blockedUserRepository.findBlockedIds(viewerId));
            hidden.addAll(blockedUserRepository.findBlockerIds(viewerId));
        }
        return hidden;
    }

    private Sort sortFor(String sort) {
        if (sort == null) {
            return Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
        }
        return switch (sort) {
            case "startingSoon" -> Sort.by(Sort.Direction.ASC, "startDate").and(Sort.by("id"));
            case "budgetLow" -> Sort.by(Sort.Direction.ASC, "budgetMax").and(Sort.by("id"));
            case "budgetHigh" -> Sort.by(Sort.Direction.DESC, "budgetMax").and(Sort.by("id"));
            default -> Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
        };
    }

    private void validateDates(TripRequest req, boolean creating) {
        if (req.endDate().isBefore(req.startDate())) {
            throw ApiException.badRequest("End date cannot be before the start date");
        }
        if (creating && req.startDate().isBefore(LocalDate.now())) {
            throw ApiException.badRequest("Start date cannot be in the past");
        }
        if (req.budgetMin() != null && req.budgetMin() > req.budgetMax()) {
            throw ApiException.badRequest("Minimum budget cannot be higher than the maximum budget");
        }
    }

    private void notifyParticipants(Trip trip, String message) {
        List<JoinRequest> participants = new ArrayList<>(
                joinRequestRepository.findByTripIdAndStatus(trip.getId(), RequestStatus.ACCEPTED));
        participants.addAll(joinRequestRepository.findByTripIdAndStatus(trip.getId(), RequestStatus.PENDING));
        for (JoinRequest jr : participants) {
            notificationService.send(jr.getRequester(), NotificationType.TRIP_CANCELLED, message, "/dashboard");
        }
    }

    private Trip find(Long id) {
        return tripRepository.findById(id).orElseThrow(() -> ApiException.notFound("Trip not found"));
    }

    /** The trip, only if the user is its host (or an admin). */
    private Trip findManageable(Long id, Long userId) {
        Trip trip = find(id);
        boolean isAdmin = SecurityUtil.currentUser().map(UserPrincipal::isAdmin).orElse(false);
        if (!trip.getHost().getId().equals(userId) && !isAdmin) {
            throw ApiException.forbidden("Only the trip host can do that");
        }
        return trip;
    }
}
