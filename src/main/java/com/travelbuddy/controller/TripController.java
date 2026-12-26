package com.travelbuddy.controller;

import com.travelbuddy.dto.CommonDtos.PageResponse;
import com.travelbuddy.dto.JoinRequestDtos.CreateJoinRequest;
import com.travelbuddy.dto.JoinRequestDtos.JoinRequestResponse;
import com.travelbuddy.dto.TripDtos.StatusRequest;
import com.travelbuddy.dto.TripDtos.TripRequest;
import com.travelbuddy.dto.TripDtos.TripResponse;
import com.travelbuddy.dto.TripDtos.TripSearchCriteria;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.JoinRequestService;
import com.travelbuddy.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;
    private final JoinRequestService joinRequestService;

    /** Explore page: GET /api/trips?q=goa&category=Beach&minBudget=5000&maxBudget=15000&sort=startingSoon */
    @GetMapping
    public PageResponse<TripResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer minBudget,
            @RequestParam(required = false) Integer maxBudget,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startFrom,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {
        return tripService.search(new TripSearchCriteria(q, category, minBudget, maxBudget, startFrom, sort), page, size);
    }

    @GetMapping("/mine")
    public List<TripResponse> mine() {
        return tripService.hostedBy(SecurityUtil.requireUserId());
    }

    @GetMapping("/joined")
    public List<TripResponse> joined() {
        return tripService.joinedBy(SecurityUtil.requireUserId());
    }

    @GetMapping("/{id}")
    public TripResponse get(@PathVariable Long id) {
        return tripService.getById(id);
    }

    /** multipart/form-data: part "data" (JSON) + optional part "image" (uploaded to Cloudinary). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TripResponse> createWithImage(
            @RequestPart("data") @Valid TripRequest data,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tripService.create(data, image, SecurityUtil.requireUserId()));
    }

    /** Plain JSON variant (no image) - handy for Postman / curl. */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TripResponse> create(@Valid @RequestBody TripRequest data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tripService.create(data, null, SecurityUtil.requireUserId()));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TripResponse updateWithImage(
            @PathVariable Long id,
            @RequestPart("data") @Valid TripRequest data,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        return tripService.update(id, data, image, SecurityUtil.requireUserId());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public TripResponse update(@PathVariable Long id, @Valid @RequestBody TripRequest data) {
        return tripService.update(id, data, null, SecurityUtil.requireUserId());
    }

    /** Body: {"status":"PUBLISHED" | "DRAFT" | "CANCELLED"} */
    @PatchMapping("/{id}/status")
    public TripResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return tripService.changeStatus(id, request.status(), SecurityUtil.requireUserId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tripService.delete(id, SecurityUtil.requireUserId());
        return ResponseEntity.noContent().build();
    }

    /** "Request to join" button. Body is optional: {"message":"..."} */
    @PostMapping("/{id}/join")
    public ResponseEntity<JoinRequestResponse> join(@PathVariable Long id,
                                                    @Valid @RequestBody(required = false) CreateJoinRequest request) {
        String message = request == null ? null : request.message();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(joinRequestService.create(id, SecurityUtil.requireUserId(), message));
    }
}
