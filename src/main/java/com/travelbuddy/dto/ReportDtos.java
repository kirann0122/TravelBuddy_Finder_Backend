package com.travelbuddy.dto;

import com.travelbuddy.entity.enums.ReportStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ReportDtos {

    private ReportDtos() {
    }

    public record CreateReportRequest(
            @NotBlank(message = "Please tell us what you are reporting") @Size(max = 150) String reason,
            @Size(max = 1500) String description,
            Long targetUserId,
            Long targetTripId) {
    }

    public record UpdateReportRequest(
            @NotNull(message = "status is required") ReportStatus status,
            @Size(max = 1000) String adminNote) {
    }

    public record ReportResponse(Long id, String reason, String description, ReportStatus status, String adminNote,
                                 Long reporterId, String reporterName, Long targetUserId, String targetUserName,
                                 Long targetTripId, String targetTripTitle, Instant createdAt, Instant resolvedAt) {
    }
}
