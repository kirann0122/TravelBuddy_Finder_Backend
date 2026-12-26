package com.travelbuddy.service;

import com.travelbuddy.dto.JoinRequestDtos.JoinRequestResponse;
import com.travelbuddy.entity.JoinRequest;
import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.NotificationType;
import com.travelbuddy.entity.enums.RequestStatus;
import com.travelbuddy.entity.enums.TripStatus;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.JoinRequestMapper;
import com.travelbuddy.repository.BlockedUserRepository;
import com.travelbuddy.repository.JoinRequestRepository;
import com.travelbuddy.repository.TripRepository;
import com.travelbuddy.repository.UserRepository;
import com.travelbuddy.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JoinRequestService {

    private final JoinRequestRepository joinRequestRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final BlockedUserRepository blockedUserRepository;
    private final JoinRequestMapper joinRequestMapper;
    private final NotificationService notificationService;

    /** A traveller asks to join a trip. */
    @Transactional
    public JoinRequestResponse create(Long tripId, Long userId, String message) {
        // lock the trip row so two requests cannot take the last free spot at the same time
        Trip trip = tripRepository.findByIdForUpdate(tripId)
                .filter(t -> t.getStatus() == TripStatus.PUBLISHED)
                .orElseThrow(() -> ApiException.notFound("Trip not found"));
        Long hostId = trip.getHost().getId();
        if (hostId.equals(userId)) {
            throw ApiException.badRequest("You cannot join your own trip");
        }
        if (trip.getEndDate().isBefore(LocalDate.now())) {
            throw ApiException.badRequest("This trip has already ended");
        }
        if (blockedUserRepository.isBlockedEitherWay(userId, hostId)) {
            throw ApiException.forbidden("You cannot send a request to this host");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> ApiException.unauthorized("Please sign in again"));

        JoinRequest jr = joinRequestRepository.findByTripIdAndRequesterId(tripId, userId).orElse(null);
        if (jr != null) {
            switch (jr.getStatus()) {
                case PENDING -> throw ApiException.conflict("You already sent a request for this trip");
                case ACCEPTED -> throw ApiException.conflict("You are already part of this trip");
                case DECLINED -> throw ApiException.conflict("The host declined your earlier request");
                default -> { /* CANCELLED: allowed to ask again */ }
            }
        }
        if (filledSpots(trip) >= trip.getCapacity()) {
            throw ApiException.conflict("This trip is full");
        }
        if (jr == null) {
            jr = new JoinRequest();
            jr.setTrip(trip);
            jr.setRequester(user);
        }
        jr.setStatus(RequestStatus.PENDING);
        jr.setRespondedAt(null);
        jr.setMessage(Texts.blankToNull(message));
        joinRequestRepository.saveAndFlush(jr);

        notificationService.send(trip.getHost(), NotificationType.JOIN_REQUEST,
                user.getFullName() + " requested to join your trip \"" + trip.getTitle() + "\".", "/join-requests");
        return joinRequestMapper.toResponse(jr);
    }

    /** Requests other travellers sent to the trips I host. */
    @Transactional(readOnly = true)
    public List<JoinRequestResponse> incoming(Long hostId) {
        return joinRequestRepository.findByTripHostIdOrderByCreatedAtDesc(hostId).stream()
                .map(joinRequestMapper::toResponse).toList();
    }

    /** Requests I sent to other trips. */
    @Transactional(readOnly = true)
    public List<JoinRequestResponse> mine(Long userId) {
        return joinRequestRepository.findByRequesterIdOrderByCreatedAtDesc(userId).stream()
                .map(joinRequestMapper::toResponse).toList();
    }

    /** The host accepts, declines or resets (PENDING) a request. */
    @Transactional
    public JoinRequestResponse updateStatus(Long requestId, RequestStatus newStatus, Long hostId) {
        JoinRequest jr = findRequest(requestId);
        Trip trip = tripRepository.findByIdForUpdate(jr.getTrip().getId())
                .orElseThrow(() -> ApiException.notFound("Trip not found"));
        if (!trip.getHost().getId().equals(hostId)) {
            throw ApiException.forbidden("Only the trip host can answer this request");
        }
        if (newStatus == RequestStatus.CANCELLED) {
            throw ApiException.badRequest("Only the traveller can cancel a request");
        }
        if (jr.getStatus() == RequestStatus.CANCELLED) {
            throw ApiException.badRequest("This request was cancelled by the traveller");
        }
        if (jr.getStatus() == newStatus) {
            return joinRequestMapper.toResponse(jr);
        }
        if (newStatus == RequestStatus.ACCEPTED) {
            if (trip.getStatus() != TripStatus.PUBLISHED) {
                throw ApiException.badRequest("This trip is not open for new travellers");
            }
            if (filledSpots(trip) >= trip.getCapacity()) {
                throw ApiException.conflict("This trip is already full");
            }
        }
        jr.setStatus(newStatus);
        jr.setRespondedAt(newStatus == RequestStatus.PENDING ? null : Instant.now());

        if (newStatus == RequestStatus.ACCEPTED) {
            notificationService.send(jr.getRequester(), NotificationType.REQUEST_ACCEPTED,
                    "Your request to join \"" + trip.getTitle() + "\" was accepted.", "/trip/" + trip.getId());
        } else if (newStatus == RequestStatus.DECLINED) {
            notificationService.send(jr.getRequester(), NotificationType.REQUEST_DECLINED,
                    "Your request to join \"" + trip.getTitle() + "\" was declined.", "/join-requests");
        }
        return joinRequestMapper.toResponse(jr);
    }

    /** The traveller withdraws a request (or leaves a trip they were accepted into). */
    @Transactional
    public JoinRequestResponse cancel(Long requestId, Long userId) {
        JoinRequest jr = findRequest(requestId);
        if (!jr.getRequester().getId().equals(userId)) {
            throw ApiException.forbidden("You can only cancel your own requests");
        }
        if (jr.getStatus() == RequestStatus.CANCELLED) {
            return joinRequestMapper.toResponse(jr);
        }
        RequestStatus previous = jr.getStatus();
        jr.setStatus(RequestStatus.CANCELLED);
        jr.setRespondedAt(Instant.now());
        if (previous == RequestStatus.PENDING || previous == RequestStatus.ACCEPTED) {
            String verb = previous == RequestStatus.ACCEPTED ? "left" : "withdrew their request for";
            notificationService.send(jr.getTrip().getHost(), NotificationType.REQUEST_CANCELLED,
                    jr.getRequester().getFullName() + " " + verb + " your trip \"" + jr.getTrip().getTitle() + "\".",
                    "/join-requests");
        }
        return joinRequestMapper.toResponse(jr);
    }

    /** Host + accepted travellers. */
    private int filledSpots(Trip trip) {
        return 1 + (int) joinRequestRepository.countByTripIdAndStatus(trip.getId(), RequestStatus.ACCEPTED);
    }

    private JoinRequest findRequest(Long id) {
        return joinRequestRepository.findById(id).orElseThrow(() -> ApiException.notFound("Request not found"));
    }
}
