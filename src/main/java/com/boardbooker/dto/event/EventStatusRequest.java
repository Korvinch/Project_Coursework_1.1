package com.boardbooker.dto.event;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EventStatusRequest {
    @NotBlank(message = "Статус обязателен")
    private String status;
}


