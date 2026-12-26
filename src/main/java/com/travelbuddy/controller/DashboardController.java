package com.travelbuddy.controller;

import com.travelbuddy.dto.DashboardDtos.DashboardResponse;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponse dashboard() {
        return dashboardService.dashboard(SecurityUtil.requireUserId());
    }
}
