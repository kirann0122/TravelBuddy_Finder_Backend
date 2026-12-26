package com.travelbuddy.controller;

import com.travelbuddy.dto.ReportDtos.CreateReportRequest;
import com.travelbuddy.dto.ReportDtos.ReportResponse;
import com.travelbuddy.dto.UserDtos.UserSummary;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.BlockService;
import com.travelbuddy.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Everything on the "Safety & support" page: reports and blocked users. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SafetyController {

    private final ReportService reportService;
    private final BlockService blockService;

    @PostMapping("/reports")
    public ResponseEntity<ReportResponse> report(@Valid @RequestBody CreateReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.create(SecurityUtil.requireUserId(), request));
    }

    @GetMapping("/reports/mine")
    public List<ReportResponse> myReports() {
        return reportService.mine(SecurityUtil.requireUserId());
    }

    @GetMapping("/blocks")
    public List<UserSummary> blockedUsers() {
        return blockService.list(SecurityUtil.requireUserId());
    }

    @PostMapping("/blocks/{userId}")
    public ResponseEntity<Void> block(@PathVariable Long userId) {
        blockService.block(SecurityUtil.requireUserId(), userId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/blocks/{userId}")
    public ResponseEntity<Void> unblock(@PathVariable Long userId) {
        blockService.unblock(SecurityUtil.requireUserId(), userId);
        return ResponseEntity.noContent().build();
    }
}
