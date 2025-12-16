package com.boardbooker.service;

import com.boardbooker.dto.registration.EventRegistrationResponse;
import com.boardbooker.dto.registration.RegistrationRequest;
import com.boardbooker.dto.registration.RegistrationUpdateRequest;
import com.boardbooker.exception.BadRequestException;
import com.boardbooker.exception.ConflictException;
import com.boardbooker.exception.ResourceNotFoundException;
import com.boardbooker.model.Event;
import com.boardbooker.model.EventRegistration;
import com.boardbooker.model.User;
import com.boardbooker.repository.EventRegistrationRepository;
import com.boardbooker.repository.EventRepository;
import com.boardbooker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventRegistrationService {

    private final EventRegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional
    public EventRegistrationResponse registerForEvent(
            UUID eventId,
            RegistrationRequest request,
            UUID userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Мероприятие", eventId));

        if (!"OPEN".equals(event.getStatus())) {
            throw new ConflictException("Регистрация на мероприятие закрыта");
        }

        if (event.getAvailableSeats() < request.getSeatsReserve()) {
            throw new ConflictException("Недостаточно свободных мест");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", userId));

        Integer minAge = event.getGame().getAgeLimit();
        if (minAge != null) {
            if (user.getBirthDate() == null) {
                throw new ConflictException(
                        "Для регистрации необходимо указать дату рождения");
            }

            int userAge = Period.between(
                    user.getBirthDate(),
                    LocalDate.now()).getYears();

            if (userAge < minAge) {
                throw new ConflictException(
                        "Минимальный возраст для участия в мероприятии — " + minAge + " лет");
            }
        }

        if (registrationRepository.existsByEvent_EventIdAndUser_UserId(eventId, userId)) {
            throw new ConflictException("Вы уже зарегистрированы на это мероприятие");
        }

        EventRegistration registration = EventRegistration.builder()
                .event(event)
                .user(user)
                .seatsReserve(request.getSeatsReserve())
                .registeredAt(OffsetDateTime.now())
                .build();

        registration = registrationRepository.save(registration);

        event.setAvailableSeats(
                event.getAvailableSeats() - request.getSeatsReserve());
        eventRepository.save(event);

        return mapToResponse(registration);
    }

    @Transactional
    public EventRegistrationResponse updateRegistration(UUID eventId, UUID registrationId,
            RegistrationUpdateRequest request, UUID userId) {
        EventRegistration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Регистрация", registrationId));

        if (!registration.getEvent().getEventId().equals(eventId)) {
            throw new BadRequestException("Регистрация не принадлежит указанному мероприятию");
        }

        if (!registration.getUser().getUserId().equals(userId)) {
            throw new BadRequestException("Вы не можете изменять чужую регистрацию");
        }

        Event event = registration.getEvent();
        int oldSeats = registration.getSeatsReserve();
        int newSeats = request.getSeatsReserve();
        int difference = newSeats - oldSeats;

        if (difference > 0) {
            if (event.getAvailableSeats() < difference) {
                throw new ConflictException("Недостаточно свободных мест");
            }
            event.setAvailableSeats(event.getAvailableSeats() - difference);
        } else {
            event.setAvailableSeats(event.getAvailableSeats() + Math.abs(difference));
        }

        registration.setSeatsReserve(newSeats);
        registration = registrationRepository.save(registration);
        eventRepository.save(event);

        return mapToResponse(registration);
    }

    @Transactional
    public void cancelRegistration(UUID eventId, UUID registrationId, UUID userId) {
        EventRegistration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Регистрация", registrationId));

        if (!registration.getEvent().getEventId().equals(eventId)) {
            throw new BadRequestException("Регистрация не принадлежит указанному мероприятию");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", userId));

        if (!registration.getUser().getUserId().equals(userId) && !"ADMIN".equals(user.getRole().getName())) {
            throw new BadRequestException("Вы не можете отменять чужую регистрацию");
        }

        Event event = registration.getEvent();
        event.setAvailableSeats(event.getAvailableSeats() + registration.getSeatsReserve());
        eventRepository.save(event);

        registrationRepository.delete(registration);
    }

    public List<EventRegistrationResponse> getUserRegistrations(UUID userId) {
        return registrationRepository.findByUser_UserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<EventRegistrationResponse> getEventRegistrations(UUID eventId) {
        return registrationRepository.findByEventWithUser(eventId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public Integer getTotalReservedSeats(UUID eventId) {
        Integer total = registrationRepository.sumSeatsReservedByEventId(eventId);
        return total != null ? total : 0;
    }

    private EventRegistrationResponse mapToResponse(EventRegistration registration) {
        return EventRegistrationResponse.builder()
                .eventRegistrationId(registration.getEventRegistrationId())
                .eventId(registration.getEvent().getEventId())
                .userId(registration.getUser().getUserId())
                .fullName(registration.getUser().getFullName())
                .seatsReserve(registration.getSeatsReserve())
                .registeredAt(registration.getRegisteredAt())
                .build();
    }
}
