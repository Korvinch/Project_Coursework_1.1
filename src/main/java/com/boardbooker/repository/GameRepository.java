package com.boardbooker.repository;

import com.boardbooker.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GameRepository extends JpaRepository<Game, UUID> {

    List<Game> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT g FROM Game g WHERE g.ageLimit <= :age OR g.ageLimit IS NULL")
    List<Game> findByAgeLimitLessThanOrEqual(@Param("age") Integer age);

    List<Game> findByMinPlayersLessThanEqualAndMaxPlayersGreaterThanEqual(Integer minPlayers, Integer maxPlayers);
}

