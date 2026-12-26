package com.travelbuddy.mapper;

import com.travelbuddy.dto.ReportDtos.ReportResponse;
import com.travelbuddy.entity.Report;
import org.springframework.stereotype.Component;

@Component
public class ReportMapper {

    public ReportResponse toResponse(Report r, String targetUserName, String targetTripTitle) {
        return new ReportResponse(r.getId(), r.getReason(), r.getDescription(), r.getStatus(), r.getAdminNote(),
                r.getReporter().getId(), r.getReporter().getFullName(), r.getTargetUserId(), targetUserName,
                r.getTargetTripId(), targetTripTitle, r.getCreatedAt(), r.getResolvedAt());
    }
}
