package com.travelbuddy.dto;

import com.travelbuddy.dto.NotificationDtos.NotificationResponse;
import com.travelbuddy.dto.TripDtos.TripResponse;

import java.util.List;

public final class DashboardDtos {

    private DashboardDtos() {
    }

    public record DashboardResponse(String fullName, long myTrips, long savedTrips, long pendingRequests,
                                    long incomingPendingRequests, long outgoingPendingRequests,
                                    long unreadNotifications, UpcomingTrip upcomingTrip,
                                    List<NotificationResponse> recentActivity) {
    }

    /** role = HOST when the user created the trip, MEMBER when the user's request was accepted. */
    public record UpcomingTrip(TripResponse trip, String role) {
    }

    public record AdminStatsResponse(long totalUsers, long totalTrips, long openReports, long reviewedReports,
                                     long pendingReview) {
    }
}
