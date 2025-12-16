package com.boardbooker.repository;

import com.boardbooker.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {

    Optional<Room> findByName(String name);

    List<Room> findByNameContainingIgnoreCase(String name);

    @Query("SELECT r FROM Room r WHERE r.capacity >= :requiredCapacity")
    List<Room> findByCapacityGreaterThanEqual(@Param("requiredCapacity") Integer requiredCapacity);
}

