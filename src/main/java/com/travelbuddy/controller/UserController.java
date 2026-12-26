package com.travelbuddy.controller;

import com.travelbuddy.dto.CommonDtos.MessageResponse;
import com.travelbuddy.dto.UserDtos.*;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse me() {
        return userService.getMe(SecurityUtil.requireUserId());
    }

    @PutMapping("/me")
    public UserResponse updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(SecurityUtil.requireUserId(), request);
    }

    @PutMapping("/me/password")
    public MessageResponse changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(SecurityUtil.requireUserId(), request);
        return new MessageResponse("Password updated");
    }

    /** multipart/form-data with a "file" part -> stored in Cloudinary. */
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse uploadAvatar(@RequestPart("file") MultipartFile file) {
        return userService.updateAvatar(SecurityUtil.requireUserId(), file);
    }

    @PostMapping(value = "/me/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse uploadCover(@RequestPart("file") MultipartFile file) {
        return userService.updateCover(SecurityUtil.requireUserId(), file);
    }

    @GetMapping("/{id}")
    public UserResponse publicProfile(@PathVariable Long id) {
        return userService.getPublicProfile(id);
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> reviews(@PathVariable Long id) {
        return userService.listReviews(id);
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<ReviewResponse> addReview(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.addReview(SecurityUtil.requireUserId(), id, request));
    }
}
