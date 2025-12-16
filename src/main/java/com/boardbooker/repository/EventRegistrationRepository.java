package com.boardbooker.repository;

import com.boardbooker.model.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, UUID> {

    List<EventRegistration> findByEvent_EventId(UUID eventId);

    List<EventRegistration> findByUser_UserId(UUID userId);

    @Query("""
                SELECT er FROM EventRegistration er
                JOIN FETCH er.user
                WHERE er.event.eventId = :eventId
            """)
    List<EventRegistration> findByEventWithUser(@Param("eventId") UUID eventId);

    Optional<EventRegistration> findByEvent_EventIdAndUser_UserId(UUID eventId, UUID userId);

    boolean existsByEvent_EventIdAndUser_UserId(UUID eventId, UUID userId);

    @Query("SELECT SUM(er.seatsReserve) FROM EventRegistration er WHERE er.event.eventId = :eventId")
    Integer sumSeatsReservedByEventId(@Param("eventId") UUID eventId);

    long countByEvent_EventId(UUID eventId);
}
