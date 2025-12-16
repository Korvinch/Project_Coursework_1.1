package com.boardbooker.repository;

import com.boardbooker.model.GameCategoryLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GameCategoryLinkRepository extends JpaRepository<GameCategoryLink, UUID> {

    List<GameCategoryLink> findByGame_GameId(UUID gameId);

    List<GameCategoryLink> findByGameCategory_GameCategoryId(UUID gameCategoryId);

    boolean existsByGame_GameIdAndGameCategory_GameCategoryId(UUID gameId, UUID gameCategoryId);

    void deleteByGame_GameIdAndGameCategory_GameCategoryId(UUID gameId, UUID gameCategoryId);
}

