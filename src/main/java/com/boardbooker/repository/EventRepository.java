package com.boardbooker.repository;

import com.boardbooker.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {

    List<Event> findByGame_GameId(UUID gameId);

    List<Event> findByRoom_RoomId(Integer roomId);

    List<Event> findByCreatedBy_UserId(UUID userId);

    List<Event> findByStatus(String status);

    List<Event> findByStartDateAfter(OffsetDateTime startDate);

    List<Event> findByStartDateBefore(OffsetDateTime startDate);

    @Query("SELECT e FROM Event e WHERE e.startDate >= :start AND e.endDate <= :end")
    List<Event> findEventsBetweenDates(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    @Query("SELECT e FROM Event e WHERE e.room.roomId = :roomId AND " +
           "((e.startDate <= :endDate AND e.endDate >= :startDate))")
    List<Event> findConflictingEvents(@Param("roomId") Integer roomId,
                                      @Param("startDate") OffsetDateTime startDate,
                                      @Param("endDate") OffsetDateTime endDate);
}

