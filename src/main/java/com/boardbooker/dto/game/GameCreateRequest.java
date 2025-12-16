package com.boardbooker.dto.game;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class GameCreateRequest {

    @NotBlank(message = "Название игры обязательно")
    @Size(max = 100, message = "Название не должно превышать 100 символов")
    private String title;

    private String description;

    @NotNull(message = "Минимальное количество игроков обязательно")
    @Min(value = 1, message = "Минимальное количество игроков должно быть больше 0")
    private Integer minPlayers;

    @NotNull(message = "Максимальное количество игроков обязательно")
    @Min(value = 1, message = "Максимальное количество игроков должно быть больше 0")
    private Integer maxPlayers;

    @Min(value = 0, message = "Возрастной лимит не может быть отрицательным")
    private Integer ageLimit;

    private List<UUID> categoryIds;
}


