package com.boardbooker.controller;

import com.boardbooker.dto.registration.EventRegistrationResponse;
import com.boardbooker.dto.registration.RegistrationRequest;
import com.boardbooker.dto.registration.RegistrationUpdateRequest;
import com.boardbooker.security.SecurityUtils;
import com.boardbooker.service.EventRegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events/{eventId}/registrations")
@RequiredArgsConstructor
public class EventRegistrationController {

    private final EventRegistrationService registrationService;

    @PostMapping
    public ResponseEntity<EventRegistrationResponse> registerForEvent(
            @PathVariable UUID eventId,
            @Valid @RequestBody RegistrationRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        EventRegistrationResponse registration = registrationService.registerForEvent(eventId, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(registration);
    }

    @PutMapping("/{registrationId}")
    public ResponseEntity<EventRegistrationResponse> updateRegistration(
            @PathVariable UUID eventId,
            @PathVariable UUID registrationId,
            @Valid @RequestBody RegistrationUpdateRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        EventRegistrationResponse registration = registrationService.updateRegistration(
                eventId, registrationId, request, userId);
        return ResponseEntity.ok(registration);
    }

    @DeleteMapping("/{registrationId}")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable UUID eventId,
            @PathVariable UUID registrationId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        registrationService.cancelRegistration(eventId, registrationId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<EventRegistrationResponse>> getEventRegistrations(@PathVariable UUID eventId) {
        List<EventRegistrationResponse> registrations = registrationService.getEventRegistrations(eventId);
        return ResponseEntity.ok(registrations);
    }
}

