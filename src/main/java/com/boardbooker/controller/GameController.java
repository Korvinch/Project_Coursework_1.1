package com.boardbooker.controller;

import com.boardbooker.dto.game.GameCreateRequest;
import com.boardbooker.dto.game.GameResponse;
import com.boardbooker.dto.game.GameUpdateRequest;
import com.boardbooker.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @GetMapping
    public ResponseEntity<Page<GameResponse>> getAllGames(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) Integer minPlayers,
            @RequestParam(required = false) Integer maxPlayers,
            @RequestParam(required = false) Integer ageLimit,
            @RequestParam(required = false) String searchQuery,
            Pageable pageable) {
        Page<GameResponse> games = gameService.getAllGames(
                categoryId, minPlayers, maxPlayers, ageLimit, searchQuery, pageable);
        return ResponseEntity.ok(games);
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameResponse> getGameById(@PathVariable UUID gameId) {
        GameResponse game = gameService.getGameById(gameId);
        return ResponseEntity.ok(game);
    }

    @PostMapping
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody GameCreateRequest request) {
        GameResponse game = gameService.createGame(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(game);
    }

    @PutMapping("/{gameId}")
    public ResponseEntity<GameResponse> updateGame(
            @PathVariable UUID gameId,
            @Valid @RequestBody GameUpdateRequest request) {
        GameResponse game = gameService.updateGame(gameId, request);
        return ResponseEntity.ok(game);
    }

    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> deleteGame(@PathVariable UUID gameId) {
        gameService.deleteGame(gameId);
        return ResponseEntity.noContent().build();
    }
}

