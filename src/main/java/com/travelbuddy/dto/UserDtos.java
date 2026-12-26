package com.travelbuddy.dto;

import com.travelbuddy.entity.enums.Role;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public final class UserDtos {

    private UserDtos() {
    }

    /** Small user card used inside trips, requests, reports... */
    public record UserSummary(Long id, String fullName, String initials, String avatarUrl, String location,
                              double rating, int ratingCount) {
    }

    /** Full profile. "email" is only filled when the user looks at their own profile (or an admin does). */
    public record UserResponse(Long id, String fullName, String email, String initials, String location, String bio,
                               List<String> interests, String avatarUrl, String coverUrl, Role role,
                               boolean enabled, double rating, int ratingCount, long tripsJoined, long tripsHosted,
                               long placesExplored, Instant createdAt) {
    }

    public record UserStats(long tripsJoined, long tripsHosted, long placesExplored) {
    }

    public record UpdateProfileRequest(
            @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
            @Size(max = 120) String location,
            @Size(max = 600, message = "Bio can be at most 600 characters") String bio,
            List<@Size(max = 60) String> interests) {
    }

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 72, message = "New password must be 8 to 72 characters") String newPassword) {
    }

    public record ReviewRequest(
            @NotNull(message = "tripId is required") Long tripId,
            @NotNull(message = "rating is required") @Min(1) @Max(5) Integer rating,
            @Size(max = 500) String comment) {
    }

    public record ReviewResponse(Long id, UserSummary reviewer, Long tripId, String tripTitle, int rating,
                                 String comment, Instant createdAt) {
    }
}
