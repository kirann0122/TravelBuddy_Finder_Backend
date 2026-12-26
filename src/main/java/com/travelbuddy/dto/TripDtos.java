package com.travelbuddy.dto;

import com.travelbuddy.dto.UserDtos.UserSummary;
import com.travelbuddy.entity.enums.TripStatus;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class TripDtos {

    private TripDtos() {
    }

    public record TripRequest(
            @NotBlank(message = "Trip title is required") @Size(max = 150) String title,
            @NotBlank(message = "Destination is required") @Size(max = 150) String destination,
            @NotNull(message = "Start date is required") LocalDate startDate,
            @NotNull(message = "End date is required") LocalDate endDate,
            @PositiveOrZero Integer budgetMin,
            @NotNull(message = "Budget is required") @PositiveOrZero Integer budgetMax,
            @NotNull(message = "Capacity is required") @Min(value = 2, message = "A group needs at least 2 people")
            @Max(50) Integer capacity,
            @Size(max = 60) String category,
            @NotBlank(message = "Description is required") @Size(max = 3000) String description,
            List<@Size(max = 60) String> interests,
            /** true (default) = publish immediately, false = save as draft. */
            Boolean publish) {
    }

    public record StatusRequest(@NotNull(message = "status is required") TripStatus status) {
    }

    public record TripResponse(Long id, String title, String destination, LocalDate startDate, LocalDate endDate,
                               long durationDays, Integer budgetMin, Integer budgetMax, int capacity,
                               int filledSpots, int spotsLeft, String category, String description, String imageUrl,
                               TripStatus status, List<String> interests, UserSummary host, boolean savedByMe,
                               String myRequestStatus, Instant createdAt) {
    }

    /** Compact trip info used inside join requests, reports, reviews. */
    public record TripSummary(Long id, String title, String destination, String imageUrl, LocalDate startDate,
                              LocalDate endDate, TripStatus status) {
    }

    /** Query parameters accepted by GET /api/trips. */
    public record TripSearchCriteria(String q, String category, Integer minBudget, Integer maxBudget,
                                     LocalDate startFrom, String sort) {
    }
}
