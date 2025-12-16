package com.boardbooker.service;

import com.boardbooker.dto.event.EventCreateRequest;
import com.boardbooker.dto.event.EventResponse;
import com.boardbooker.dto.event.EventUpdateRequest;
import com.boardbooker.exception.BadRequestException;
import com.boardbooker.exception.ResourceNotFoundException;
import com.boardbooker.exception.UnauthorizedException;
import com.boardbooker.model.Event;
import com.boardbooker.model.Game;
import com.boardbooker.model.Room;
import com.boardbooker.model.User;
import com.boardbooker.repository.EventRepository;
import com.boardbooker.repository.GameRepository;
import com.boardbooker.repository.RoomRepository;
import com.boardbooker.repository.UserRepository;
import com.boardbooker.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final GameRepository gameRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final EventRegistrationService registrationService;

    public Page<EventResponse> getAllEvents(UUID gameId, Integer roomId, String status,
            OffsetDateTime from, OffsetDateTime to, Pageable pageable) {
        List<Event> allEvents = eventRepository.findAll();
        Stream<Event> eventStream = allEvents.stream();

        if (gameId != null) {
            eventStream = eventStream.filter(event -> event.getGame().getGameId().equals(gameId));
        }

        if (roomId != null) {
            eventStream = eventStream.filter(event -> event.getRoom().getRoomId().equals(roomId));
        }

        if (status != null && !status.isBlank()) {
            eventStream = eventStream.filter(event -> event.getStatus().equals(status));
        }

        if (from != null) {
            eventStream = eventStream
                    .filter(event -> event.getStartDate().isAfter(from) || event.getStartDate().isEqual(from));
        }

        if (to != null) {
            eventStream = eventStream
                    .filter(event -> event.getEndDate().isBefore(to) || event.getEndDate().isEqual(to));
        }

        List<Event> filteredEvents = eventStream.collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredEvents.size());
        List<Event> pagedEvents = start < filteredEvents.size()
                ? filteredEvents.subList(start, end)
                : List.of();

        Page<Event> eventPage = new PageImpl<>(pagedEvents, pageable, filteredEvents.size());
        return eventPage.map(this::mapToResponse);
    }

    public EventResponse getEventById(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Мероприятие", eventId));
        return mapToResponse(event);
    }

    @Transactional
    public EventResponse createEvent(EventCreateRequest request, UUID createdByUserId) {
        validateEventDates(request.getStartDate(), request.getEndDate());

        Game game = gameRepository.findById(request.getGameId())
                .orElseThrow(() -> new ResourceNotFoundException("Игра", request.getGameId()));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Помещение", request.getRoomId()));

        User createdBy = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", createdByUserId));

        if (request.getAvailableSeats() > room.getCapacity()) {
            throw new BadRequestException("Доступное количество мест не может превышать вместимость помещения");
        }

        List<Event> conflictingEvents = eventRepository.findConflictingEvents(
                room.getRoomId(), request.getStartDate(), request.getEndDate());
        if (!conflictingEvents.isEmpty()) {
            throw new BadRequestException("Помещение уже занято в указанное время");
        }

        Event event = Event.builder()
                .game(game)
                .room(room)
                .createdBy(createdBy)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .availableSeats(request.getAvailableSeats())
                .status(request.getStatus() != null ? request.getStatus() : "OPEN")
                .createdAt(OffsetDateTime.now())
                .build();

        event = eventRepository.save(event);
        return mapToResponse(event);
    }

    @Transactional
    public EventResponse updateEvent(UUID eventId, EventUpdateRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Мероприятие", eventId));

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        if (!event.getCreatedBy().getUserId().equals(currentUserId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("Вы не можете изменять это мероприятие");
        }

        if (request.getStartDate() != null) {
            event.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            event.setEndDate(request.getEndDate());
        }

        if (event.getStartDate() != null && event.getEndDate() != null) {
            validateEventDates(event.getStartDate(), event.getEndDate());
        }

        if (request.getGameId() != null) {
            Game game = gameRepository.findById(request.getGameId())
                    .orElseThrow(() -> new ResourceNotFoundException("Игра", request.getGameId()));
            event.setGame(game);
        }

        if (request.getRoomId() != null) {
            Room room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Помещение", request.getRoomId()));
            event.setRoom(room);
        }

        if (request.getAvailableSeats() != null) {
            Integer totalReserved = registrationService.getTotalReservedSeats(eventId);
            if (request.getAvailableSeats() < totalReserved) {
                throw new BadRequestException(
                        String.format("Недостаточно мест. Уже зарезервировано: %d", totalReserved));
            }
            event.setAvailableSeats(request.getAvailableSeats());
        }

        if (request.getStatus() != null) {
            event.setStatus(request.getStatus());
        }

        event = eventRepository.save(event);
        return mapToResponse(event);
    }

    @Transactional
    public void updateEventStatus(UUID eventId, String status) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Мероприятие", eventId));

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        if (!event.getCreatedBy().getUserId().equals(currentUserId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("Вы не можете изменять статус этого мероприятия");
        }

        event.setStatus(status);
        eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Мероприятие", eventId));

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        if (!event.getCreatedBy().getUserId().equals(currentUserId) && !SecurityUtils.isAdmin()) {
            throw new UnauthorizedException("Вы не можете удалять это мероприятие");
        }

        eventRepository.delete(event);
    }

    private void validateEventDates(OffsetDateTime startDate, OffsetDateTime endDate) {
        if (startDate.isAfter(endDate) || startDate.isEqual(endDate)) {
            throw new BadRequestException("Дата начала должна быть раньше даты окончания");
        }

        if (startDate.isBefore(OffsetDateTime.now())) {
            throw new BadRequestException("Дата начала не может быть в прошлом");
        }
    }

    private EventResponse mapToResponse(Event event) {
        return EventResponse.builder()
                .eventId(event.getEventId())
                .gameId(event.getGame().getGameId())
                .roomId(event.getRoom().getRoomId())
                .createdBy(event.getCreatedBy().getUserId())
                .startDate(event.getStartDate())
                .endDate(event.getEndDate())
                .availableSeats(event.getAvailableSeats())
                .status(event.getStatus())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
