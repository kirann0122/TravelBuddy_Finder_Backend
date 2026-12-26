package com.travelbuddy.controller;

import com.travelbuddy.dto.TripDtos.TripResponse;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.SavedTripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saved-trips")
@RequiredArgsConstructor
public class SavedTripController {

    private final SavedTripService savedTripService;

    @GetMapping
    public List<TripResponse> list() {
        return savedTripService.list(SecurityUtil.requireUserId());
    }

    @PostMapping("/{tripId}")
    public TripResponse save(@PathVariable Long tripId) {
        return savedTripService.save(tripId, SecurityUtil.requireUserId());
    }

    @DeleteMapping("/{tripId}")
    public ResponseEntity<Void> unsave(@PathVariable Long tripId) {
        savedTripService.unsave(tripId, SecurityUtil.requireUserId());
        return ResponseEntity.noContent().build();
    }
}
