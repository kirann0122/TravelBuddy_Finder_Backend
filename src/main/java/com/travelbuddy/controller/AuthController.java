package com.travelbuddy.controller;

import com.travelbuddy.dto.AuthDtos.AuthResponse;
import com.travelbuddy.dto.AuthDtos.LoginRequest;
import com.travelbuddy.dto.AuthDtos.RegisterRequest;
import com.travelbuddy.dto.UserDtos.UserResponse;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.AuthService;
import com.travelbuddy.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Returns the user behind the token; the React app calls this on page load. */
    @GetMapping("/me")
    public UserResponse me() {
        return userService.getMe(SecurityUtil.requireUserId());
    }
}
