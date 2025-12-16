package com.boardbooker.service;

import com.boardbooker.dto.game.GameCreateRequest;
import com.boardbooker.dto.game.GameResponse;
import com.boardbooker.dto.game.GameUpdateRequest;
import com.boardbooker.dto.game.CategoryInfo;
import com.boardbooker.exception.BadRequestException;
import com.boardbooker.exception.ConflictException;
import com.boardbooker.exception.ResourceNotFoundException;
import com.boardbooker.model.Game;
import com.boardbooker.model.GameCategory;
import com.boardbooker.model.GameCategoryLink;
import com.boardbooker.repository.GameCategoryLinkRepository;
import com.boardbooker.repository.GameCategoryRepository;
import com.boardbooker.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository gameRepository;
    private final GameCategoryRepository gameCategoryRepository;
    private final GameCategoryLinkRepository gameCategoryLinkRepository;

    public Page<GameResponse> getAllGames(UUID categoryId, Integer minPlayers, Integer maxPlayers,
            Integer ageLimit, String searchQuery, Pageable pageable) {
        List<Game> allGames = gameRepository.findAll();
        Stream<Game> gameStream = allGames.stream();

        if (categoryId != null) {
            List<UUID> gameIds = gameCategoryLinkRepository.findByGameCategory_GameCategoryId(categoryId)
                    .stream()
                    .map(link -> link.getGame().getGameId())
                    .collect(Collectors.toList());
            gameStream = gameStream.filter(game -> gameIds.contains(game.getGameId()));
        }

        if (minPlayers != null) {
            gameStream = gameStream.filter(game -> game.getMinPlayers() <= minPlayers);
        }

        if (maxPlayers != null) {
            gameStream = gameStream.filter(game -> game.getMaxPlayers() >= maxPlayers);
        }

        if (ageLimit != null) {
            gameStream = gameStream.filter(game -> game.getAgeLimit() == null || game.getAgeLimit() <= ageLimit);
        }

        if (searchQuery != null && !searchQuery.isBlank()) {
            String query = searchQuery.toLowerCase();
            gameStream = gameStream.filter(game -> game.getTitle().toLowerCase().contains(query) ||
                    (game.getDescription() != null && game.getDescription().toLowerCase().contains(query)));
        }

        List<Game> filteredGames = gameStream.collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredGames.size());
        List<Game> pagedGames = start < filteredGames.size()
                ? filteredGames.subList(start, end)
                : List.of();

        Page<Game> gamePage = new PageImpl<>(pagedGames, pageable, filteredGames.size());
        return gamePage.map(this::mapToResponse);
    }

    public GameResponse getGameById(UUID gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра", gameId));
        return mapToResponse(game);
    }

    @Transactional
    public GameResponse createGame(GameCreateRequest request) {
        if (request.getMinPlayers() > request.getMaxPlayers()) {
            throw new BadRequestException("Минимальное количество игроков не может быть больше максимального");
        }

        Game game = Game.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .minPlayers(request.getMinPlayers())
                .maxPlayers(request.getMaxPlayers())
                .ageLimit(request.getAgeLimit())
                .build();

        game = gameRepository.save(game);

        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            for (UUID categoryId : request.getCategoryIds()) {
                GameCategory category = gameCategoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Категория", categoryId));

                GameCategoryLink link = GameCategoryLink.builder()
                        .game(game)
                        .gameCategory(category)
                        .build();

                gameCategoryLinkRepository.save(link);
            }
        }

        return mapToResponse(game);
    }

    @Transactional
    public GameResponse updateGame(UUID gameId, GameUpdateRequest request) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра", gameId));

        if (request.getTitle() != null) {
            game.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            game.setDescription(request.getDescription());
        }
        if (request.getMinPlayers() != null) {
            game.setMinPlayers(request.getMinPlayers());
        }
        if (request.getMaxPlayers() != null) {
            game.setMaxPlayers(request.getMaxPlayers());
        }
        if (request.getAgeLimit() != null) {
            game.setAgeLimit(request.getAgeLimit());
        }

        if (request.getMinPlayers() != null && request.getMaxPlayers() != null) {
            if (game.getMinPlayers() > game.getMaxPlayers()) {
                throw new BadRequestException("Минимальное количество игроков не может быть больше максимального");
            }
        }

        game = gameRepository.save(game);

        if (request.getCategoryIds() != null) {
            gameCategoryLinkRepository.findByGame_GameId(gameId)
                    .forEach(gameCategoryLinkRepository::delete);

            for (UUID categoryId : request.getCategoryIds()) {
                GameCategory category = gameCategoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Категория", categoryId));

                GameCategoryLink link = GameCategoryLink.builder()
                        .game(game)
                        .gameCategory(category)
                        .build();

                gameCategoryLinkRepository.save(link);
            }
        }

        return mapToResponse(game);
    }

    @Transactional
    public void deleteGame(UUID gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра", gameId));

        if (!game.getEvents().isEmpty()) {
            throw new ConflictException(
                    "Невозможно удалить игру, так как по ней существуют мероприятия");
        }

        gameCategoryLinkRepository.findByGame_GameId(gameId)
                .forEach(gameCategoryLinkRepository::delete);

        gameRepository.delete(game);
    }

    private GameResponse mapToResponse(Game game) {
        List<CategoryInfo> categories = game.getCategoryLinks().stream()
                .map(link -> CategoryInfo.builder()
                        .gameCategoryId(link.getGameCategory().getGameCategoryId())
                        .name(link.getGameCategory().getName())
                        .build())
                .collect(Collectors.toList());

        return GameResponse.builder()
                .gameId(game.getGameId())
                .title(game.getTitle())
                .description(game.getDescription())
                .minPlayers(game.getMinPlayers())
                .maxPlayers(game.getMaxPlayers())
                .ageLimit(game.getAgeLimit())
                .categories(categories)
                .build();
    }
}
