package com.travelbuddy.service;

import com.travelbuddy.dto.ReportDtos.CreateReportRequest;
import com.travelbuddy.dto.ReportDtos.ReportResponse;
import com.travelbuddy.entity.Report;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.NotificationType;
import com.travelbuddy.entity.enums.ReportStatus;
import com.travelbuddy.entity.enums.Role;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.ReportMapper;
import com.travelbuddy.repository.ReportRepository;
import com.travelbuddy.repository.TripRepository;
import com.travelbuddy.repository.UserRepository;
import com.travelbuddy.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final ReportMapper reportMapper;
    private final NotificationService notificationService;

    @Transactional
    public ReportResponse create(Long reporterId, CreateReportRequest req) {
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> ApiException.unauthorized("Please sign in again"));
        if (req.targetUserId() != null && !userRepository.existsById(req.targetUserId())) {
            throw ApiException.notFound("The reported user does not exist");
        }
        if (req.targetTripId() != null && !tripRepository.existsById(req.targetTripId())) {
            throw ApiException.notFound("The reported trip does not exist");
        }
        Report report = new Report();
        report.setReporter(reporter);
        report.setReason(req.reason().trim());
        report.setDescription(Texts.blankToNull(req.description()));
        report.setTargetUserId(req.targetUserId());
        report.setTargetTripId(req.targetTripId());
        report.setStatus(ReportStatus.OPEN);
        reportRepository.save(report);

        for (User admin : userRepository.findByRole(Role.ADMIN)) {
            notificationService.send(admin, NotificationType.INFO,
                    "New report from " + reporter.getFullName() + ": " + report.getReason(), "/admin");
        }
        return resolveNames(report);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> mine(Long userId) {
        return reportRepository.findByReporterIdOrderByCreatedAtDesc(userId).stream().map(this::resolveNames).toList();
    }

    /** Looks up the names of the reported user / trip so the UI can show them. */
    public ReportResponse resolveNames(Report r) {
        String userName = r.getTargetUserId() == null ? null
                : userRepository.findById(r.getTargetUserId()).map(User::getFullName).orElse("(deleted user)");
        String tripTitle = r.getTargetTripId() == null ? null
                : tripRepository.findById(r.getTargetTripId()).map(t -> t.getTitle()).orElse("(deleted trip)");
        return reportMapper.toResponse(r, userName, tripTitle);
    }
}
