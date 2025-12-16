package com.boardbooker.controller;

import com.boardbooker.dto.registration.EventRegistrationResponse;
import com.boardbooker.dto.user.UserResponse;
import com.boardbooker.security.SecurityUtils;
import com.boardbooker.service.EventRegistrationService;
import com.boardbooker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final EventRegistrationService registrationService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        UUID userId = SecurityUtils.getCurrentUserId();
        UserResponse user = userService.getCurrentUser(userId);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/me/registrations")
    public ResponseEntity<List<EventRegistrationResponse>> getMyRegistrations() {
        UUID userId = SecurityUtils.getCurrentUserId();
        List<EventRegistrationResponse> registrations = registrationService.getUserRegistrations(userId);
        return ResponseEntity.ok(registrations);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}

