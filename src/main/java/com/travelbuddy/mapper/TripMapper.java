package com.travelbuddy.mapper;

import com.travelbuddy.dto.TripDtos.TripRequest;
import com.travelbuddy.dto.TripDtos.TripResponse;
import com.travelbuddy.dto.TripDtos.TripSummary;
import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.enums.RequestStatus;
import com.travelbuddy.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class TripMapper {

    private final UserMapper userMapper;

    /** Copies the editable fields of a request onto a (new or existing) trip. */
    public void applyRequest(Trip trip, TripRequest req) {
        trip.setTitle(req.title().trim());
        trip.setDestination(req.destination().trim());
        trip.setStartDate(req.startDate());
        trip.setEndDate(req.endDate());
        trip.setBudgetMax(req.budgetMax());
        trip.setBudgetMin(req.budgetMin());
        trip.setCapacity(req.capacity());
        trip.setCategory(Texts.blankToNull(req.category()));
        trip.setDescription(req.description().trim());
        trip.getInterests().clear();
        trip.getInterests().addAll(Texts.cleanTags(req.interests()));
    }

    /**
     * @param filledSpots host + accepted travellers
     * @param saved       whether the current user saved this trip
     * @param myRequest   status of the current user's join request (null when none)
     */
    public TripResponse toResponse(Trip trip, int filledSpots, boolean saved, RequestStatus myRequest) {
        long days = ChronoUnit.DAYS.between(trip.getStartDate(), trip.getEndDate()) + 1;
        return new TripResponse(trip.getId(), trip.getTitle(), trip.getDestination(), trip.getStartDate(),
                trip.getEndDate(), days, trip.getBudgetMin(), trip.getBudgetMax(), trip.getCapacity(), filledSpots,
                Math.max(0, trip.getCapacity() - filledSpots), trip.getCategory(), trip.getDescription(),
                trip.getImageUrl(), trip.getStatus(), new ArrayList<>(trip.getInterests()),
                userMapper.toSummary(trip.getHost()), saved, myRequest == null ? null : myRequest.name(),
                trip.getCreatedAt());
    }

    public TripSummary toSummary(Trip trip) {
        return new TripSummary(trip.getId(), trip.getTitle(), trip.getDestination(), trip.getImageUrl(),
                trip.getStartDate(), trip.getEndDate(), trip.getStatus());
    }
}
