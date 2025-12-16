package com.boardbooker.dto.event;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class EventUpdateRequest {

    private UUID gameId;
    private Integer roomId;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;

    @Min(value = 0, message = "Доступное количество мест не может быть отрицательным")
    private Integer availableSeats;

    @Size(max = 20, message = "Статус не должен превышать 20 символов")
    private String status;
}


