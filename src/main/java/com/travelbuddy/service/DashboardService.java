package com.travelbuddy.service;

import com.travelbuddy.dto.DashboardDtos.DashboardResponse;
import com.travelbuddy.dto.DashboardDtos.UpcomingTrip;
import com.travelbuddy.dto.NotificationDtos.NotificationResponse;
import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.RequestStatus;
import com.travelbuddy.entity.enums.TripStatus;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final SavedTripRepository savedTripRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final TripService tripService;

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> ApiException.unauthorized("Please sign in again"));
        LocalDate today = LocalDate.now();

        long hosted = tripRepository.countByHostIdAndStatusNot(userId, TripStatus.DRAFT);
        long joined = joinRequestRepository.countByRequesterIdAndStatus(userId, RequestStatus.ACCEPTED);
        long incoming = joinRequestRepository.countByTripHostIdAndStatus(userId, RequestStatus.PENDING);
        long outgoing = joinRequestRepository.countByRequesterIdAndStatus(userId, RequestStatus.PENDING);

        // upcoming = the nearest trip I host or was accepted into
        List<Trip> candidates = new ArrayList<>(tripRepository
                .findByHostIdAndStatusAndEndDateGreaterThanEqualOrderByStartDateAsc(userId, TripStatus.PUBLISHED, today));
        List<Long> hostedIds = candidates.stream().map(Trip::getId).toList();
        tripRepository.findJoinedTrips(userId, RequestStatus.ACCEPTED).stream()
                .filter(t -> t.getStatus() == TripStatus.PUBLISHED && !t.getEndDate().isBefore(today))
                .forEach(candidates::add);
        UpcomingTrip upcoming = candidates.stream()
                .min(Comparator.comparing(Trip::getStartDate))
                .map(t -> new UpcomingTrip(tripService.toResponse(t, userId), hostedIds.contains(t.getId()) ? "HOST" : "MEMBER"))
                .orElse(null);

        List<NotificationResponse> recent = notificationService.list(userId, 3);
        return new DashboardResponse(user.getFullName(), hosted + joined, savedTripRepository.countByUserId(userId),
                incoming + outgoing, incoming, outgoing, notificationRepository.countByUserIdAndSeenFalse(userId),
                upcoming, recent);
    }
}
