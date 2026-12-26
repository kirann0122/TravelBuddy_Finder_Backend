package com.travelbuddy.service;

import com.travelbuddy.dto.AuthDtos.AuthResponse;
import com.travelbuddy.dto.AuthDtos.LoginRequest;
import com.travelbuddy.dto.AuthDtos.RegisterRequest;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.NotificationType;
import com.travelbuddy.entity.enums.Role;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.UserMapper;
import com.travelbuddy.repository.UserRepository;
import com.travelbuddy.security.JwtService;
import com.travelbuddy.security.UserPrincipal;
import com.travelbuddy.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (req.confirmPassword() != null && !req.confirmPassword().equals(req.password())) {
            throw ApiException.badRequest("Passwords do not match");
        }
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setLocation(Texts.blankToNull(req.location()));
        user.setRole(Role.USER);
        user.getInterests().addAll(Texts.cleanTags(req.interests()));
        userRepository.save(user);

        notificationService.send(user, NotificationType.WELCOME,
                "Welcome to Travel Buddy Finder, " + user.getFullName() + "! Complete your profile to improve your matches.",
                "/profile");
        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw ApiException.unauthorized("Invalid email or password");
        }
        if (!user.isEnabled()) {
            throw ApiException.forbidden("Your account has been suspended. Please contact support.");
        }
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, "Bearer",
                userMapper.toResponse(user, userService.statsFor(user.getId()), true));
    }
}
