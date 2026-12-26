package com.travelbuddy.controller;

import com.travelbuddy.dto.CommonDtos.PageResponse;
import com.travelbuddy.dto.DashboardDtos.AdminStatsResponse;
import com.travelbuddy.dto.ReportDtos.ReportResponse;
import com.travelbuddy.dto.ReportDtos.UpdateReportRequest;
import com.travelbuddy.dto.UserDtos.UserResponse;
import com.travelbuddy.entity.enums.ReportStatus;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.AdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Moderation tools - only users with role ADMIN can call /api/admin/**. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    public record EnabledRequest(@NotNull(message = "enabled is required") Boolean enabled) {
    }

    private final AdminService adminService;

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.stats();
    }

    @GetMapping("/reports")
    public PageResponse<ReportResponse> reports(@RequestParam(required = false) ReportStatus status,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "50") int size) {
        return adminService.reports(status, page, size);
    }

    @PatchMapping("/reports/{id}")
    public ReportResponse updateReport(@PathVariable Long id, @Valid @RequestBody UpdateReportRequest request) {
        return adminService.updateReport(id, request);
    }

    @GetMapping("/users")
    public PageResponse<UserResponse> users(@RequestParam(required = false) String q,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return adminService.users(q, page, size);
    }

    /** Suspend or re-activate an account. Body: {"enabled": false} */
    @PatchMapping("/users/{id}/enabled")
    public UserResponse setEnabled(@PathVariable Long id, @Valid @RequestBody EnabledRequest request) {
        return adminService.setUserEnabled(id, request.enabled(), SecurityUtil.requireUserId());
    }
}
