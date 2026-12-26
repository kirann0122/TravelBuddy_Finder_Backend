package com.travelbuddy.controller;

import com.travelbuddy.dto.JoinRequestDtos.JoinRequestResponse;
import com.travelbuddy.dto.JoinRequestDtos.StatusUpdateRequest;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.JoinRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/join-requests")
@RequiredArgsConstructor
public class JoinRequestController {

    private final JoinRequestService joinRequestService;

    /** "Incoming requests" tab - people who want to join my trips. */
    @GetMapping("/incoming")
    public List<JoinRequestResponse> incoming() {
        return joinRequestService.incoming(SecurityUtil.requireUserId());
    }

    /** "My requests" tab. */
    @GetMapping("/mine")
    public List<JoinRequestResponse> mine() {
        return joinRequestService.mine(SecurityUtil.requireUserId());
    }

    /** Host answers a request. Body: {"status":"ACCEPTED" | "DECLINED" | "PENDING"} */
    @PatchMapping("/{id}/status")
    public JoinRequestResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return joinRequestService.updateStatus(id, request.status(), SecurityUtil.requireUserId());
    }

    /** Traveller withdraws their request. */
    @DeleteMapping("/{id}")
    public JoinRequestResponse cancel(@PathVariable Long id) {
        return joinRequestService.cancel(id, SecurityUtil.requireUserId());
    }
}
