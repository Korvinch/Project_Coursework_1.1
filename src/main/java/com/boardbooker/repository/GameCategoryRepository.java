package com.boardbooker.repository;

import com.boardbooker.model.GameCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameCategoryRepository extends JpaRepository<GameCategory, UUID> {

    Optional<GameCategory> findByName(String name);

    List<GameCategory> findByNameContainingIgnoreCase(String name);
}

