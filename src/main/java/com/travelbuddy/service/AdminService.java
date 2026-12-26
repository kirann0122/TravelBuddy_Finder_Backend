package com.travelbuddy.service;

import com.travelbuddy.dto.CommonDtos.PageResponse;
import com.travelbuddy.dto.DashboardDtos.AdminStatsResponse;
import com.travelbuddy.dto.ReportDtos.ReportResponse;
import com.travelbuddy.dto.ReportDtos.UpdateReportRequest;
import com.travelbuddy.dto.UserDtos.UserResponse;
import com.travelbuddy.entity.Report;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.NotificationType;
import com.travelbuddy.entity.enums.ReportStatus;
import com.travelbuddy.entity.enums.Role;
import com.travelbuddy.entity.enums.TripStatus;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.UserMapper;
import com.travelbuddy.repository.ReportRepository;
import com.travelbuddy.repository.TripRepository;
import com.travelbuddy.repository.UserRepository;
import com.travelbuddy.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final ReportRepository reportRepository;
    private final ReportService reportService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        long reviewed = reportRepository.countByStatus(ReportStatus.RESOLVED)
                + reportRepository.countByStatus(ReportStatus.DISMISSED);
        return new AdminStatsResponse(userRepository.count(), tripRepository.countByStatus(TripStatus.PUBLISHED),
                reportRepository.countByStatus(ReportStatus.OPEN), reviewed,
                reportRepository.countByStatus(ReportStatus.UNDER_REVIEW));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> reports(ReportStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Report> result = status == null ? reportRepository.findAll(pageable)
                : reportRepository.findByStatus(status, pageable);
        return PageResponse.of(result, reportService::resolveNames);
    }

    @Transactional
    public ReportResponse updateReport(Long id, UpdateReportRequest req) {
        Report report = reportRepository.findById(id).orElseThrow(() -> ApiException.notFound("Report not found"));
        report.setStatus(req.status());
        report.setAdminNote(Texts.blankToNull(req.adminNote()));
        boolean closed = req.status() == ReportStatus.RESOLVED || req.status() == ReportStatus.DISMISSED;
        report.setResolvedAt(closed ? Instant.now() : null);
        if (req.status() != ReportStatus.OPEN) {
            notificationService.send(report.getReporter(), NotificationType.REPORT_UPDATE,
                    "Your report \"" + report.getReason() + "\" is now "
                            + req.status().name().toLowerCase().replace('_', ' ') + ".", "/safety");
        }
        return reportService.resolveNames(report);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> users(String q, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> result = userRepository.search(q == null ? "" : q.trim(), pageable);
        return PageResponse.of(result,
                result.getContent().stream()
                        .map(u -> userMapper.toResponse(u, userService.statsFor(u.getId()), true)).toList());
    }

    /** Suspend (enabled=false) or re-activate a traveller. */
    @Transactional
    public UserResponse setUserEnabled(Long targetId, boolean enabled, Long adminId) {
        User user = userRepository.findById(targetId).orElseThrow(() -> ApiException.notFound("User not found"));
        if (user.getId().equals(adminId) || user.getRole() == Role.ADMIN) {
            throw ApiException.badRequest("Administrator accounts cannot be suspended");
        }
        user.setEnabled(enabled);
        return userMapper.toResponse(user, userService.statsFor(user.getId()), true);
    }
}
