package com.boardbooker.dto.event;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class EventCreateRequest {

    @NotNull(message = "ID игры обязателен")
    private UUID gameId;

    @NotNull(message = "ID помещения обязателен")
    private Integer roomId;

    @NotNull(message = "Дата начала обязательна")
    private OffsetDateTime startDate;

    @NotNull(message = "Дата окончания обязательна")
    private OffsetDateTime endDate;

    @NotNull(message = "Доступное количество мест обязательно")
    @Min(value = 0, message = "Доступное количество мест не может быть отрицательным")
    private Integer availableSeats;

    @Size(max = 20, message = "Статус не должен превышать 20 символов")
    private String status;
}


