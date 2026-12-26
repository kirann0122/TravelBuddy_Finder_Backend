package com.travelbuddy.mapper;

import com.travelbuddy.dto.UserDtos.UserResponse;
import com.travelbuddy.dto.UserDtos.UserStats;
import com.travelbuddy.dto.UserDtos.UserSummary;
import com.travelbuddy.entity.User;
import com.travelbuddy.util.Texts;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/** Converts User entities to the JSON objects sent to the React app. */
@Component
public class UserMapper {

    public UserSummary toSummary(User user) {
        if (user == null) {
            return null;
        }
        return new UserSummary(user.getId(), user.getFullName(), Texts.initials(user.getFullName()),
                user.getAvatarUrl(), user.getLocation(), round(user.getRatingAverage()), user.getRatingCount());
    }

    public UserResponse toResponse(User user, UserStats stats, boolean includeEmail) {
        return new UserResponse(user.getId(), user.getFullName(), includeEmail ? user.getEmail() : null,
                Texts.initials(user.getFullName()), user.getLocation(), user.getBio(),
                new ArrayList<>(user.getInterests()), user.getAvatarUrl(), user.getCoverUrl(), user.getRole(),
                user.isEnabled(), round(user.getRatingAverage()), user.getRatingCount(),
                stats.tripsJoined(), stats.tripsHosted(), stats.placesExplored(), user.getCreatedAt());
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
