package com.travelbuddy.dto;

import com.travelbuddy.dto.TripDtos.TripSummary;
import com.travelbuddy.dto.UserDtos.UserSummary;
import com.travelbuddy.entity.enums.RequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class JoinRequestDtos {

    private JoinRequestDtos() {
    }

    public record CreateJoinRequest(@Size(max = 500, message = "Message can be at most 500 characters") String message) {
    }

    public record StatusUpdateRequest(@NotNull(message = "status is required") RequestStatus status) {
    }

    public record JoinRequestResponse(Long id, RequestStatus status, String message, Instant createdAt,
                                      Instant respondedAt, TripSummary trip, UserSummary requester,
                                      UserSummary host) {
    }
}
