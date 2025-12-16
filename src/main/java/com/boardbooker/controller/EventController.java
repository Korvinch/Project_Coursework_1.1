package com.boardbooker.controller;

import com.boardbooker.dto.event.EventCreateRequest;
import com.boardbooker.dto.event.EventResponse;
import com.boardbooker.dto.event.EventStatusRequest;
import com.boardbooker.dto.event.EventUpdateRequest;
import com.boardbooker.security.SecurityUtils;
import com.boardbooker.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<Page<EventResponse>> getAllEvents(
            @RequestParam(required = false) UUID gameId,
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) OffsetDateTime from,
            @RequestParam(required = false) OffsetDateTime to,
            Pageable pageable) {
        Page<EventResponse> events = eventService.getAllEvents(
                gameId, roomId, status, from, to, pageable);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable UUID eventId) {
        EventResponse event = eventService.getEventById(eventId);
        return ResponseEntity.ok(event);
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventCreateRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        EventResponse event = eventService.createEvent(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(event);
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable UUID eventId,
            @Valid @RequestBody EventUpdateRequest request) {
        EventResponse event = eventService.updateEvent(eventId, request);
        return ResponseEntity.ok(event);
    }

    @PatchMapping("/{eventId}/status")
    public ResponseEntity<Void> updateEventStatus(
            @PathVariable UUID eventId,
            @Valid @RequestBody EventStatusRequest request) {
        eventService.updateEventStatus(eventId, request.getStatus());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> deleteEvent(@PathVariable UUID eventId) {
        eventService.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }
}

