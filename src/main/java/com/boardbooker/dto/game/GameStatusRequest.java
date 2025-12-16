package com.boardbooker.dto.game;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GameStatusRequest {
    @NotBlank(message = "Статус обязателен")
    private String status;
}


