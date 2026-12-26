package com.travelbuddy.service;

import com.travelbuddy.dto.TripDtos.TripResponse;
import com.travelbuddy.entity.SavedTrip;
import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.enums.TripStatus;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.repository.SavedTripRepository;
import com.travelbuddy.repository.TripRepository;
import com.travelbuddy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SavedTripService {

    private final SavedTripRepository savedTripRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final TripService tripService;

    @Transactional
    public TripResponse save(Long tripId, Long userId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getStatus() == TripStatus.PUBLISHED)
                .orElseThrow(() -> ApiException.notFound("Trip not found"));
        if (!savedTripRepository.existsByUserIdAndTripId(userId, tripId)) {
            SavedTrip saved = new SavedTrip();
            saved.setTrip(trip);
            saved.setUser(userRepository.getReferenceById(userId));
            savedTripRepository.save(saved);
        }
        return tripService.toResponse(trip, userId);
    }

    @Transactional
    public void unsave(Long tripId, Long userId) {
        savedTripRepository.findByUserIdAndTripId(userId, tripId).ifPresent(savedTripRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<TripResponse> list(Long userId) {
        List<Trip> trips = savedTripRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(SavedTrip::getTrip)
                .filter(t -> t.getStatus() == TripStatus.PUBLISHED)
                .toList();
        return tripService.toResponses(trips, userId);
    }
}
