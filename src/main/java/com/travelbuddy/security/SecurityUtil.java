package com.travelbuddy.security;

import com.travelbuddy.exception.ApiException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtil {

    private SecurityUtil() {
    }

    /** The logged in user, or empty for anonymous visitors. */
    public static Optional<UserPrincipal> currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserPrincipal principal) {
            return Optional.of(principal);
        }
        return Optional.empty();
    }

    public static UserPrincipal requireUser() {
        return currentUser().orElseThrow(() -> ApiException.unauthorized("Please sign in to continue"));
    }

    public static Long requireUserId() {
        return requireUser().getId();
    }

    /** Id of the logged in user, or null for anonymous visitors. */
    public static Long currentUserIdOrNull() {
        return currentUser().map(UserPrincipal::getId).orElse(null);
    }
}
