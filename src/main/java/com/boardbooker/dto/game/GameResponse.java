package com.boardbooker.dto.game;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameResponse {
    private UUID gameId;
    private String title;
    private String description;
    private Integer minPlayers;
    private Integer maxPlayers;
    private Integer ageLimit;
    private List<CategoryInfo> categories;
}


