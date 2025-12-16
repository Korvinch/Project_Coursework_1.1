package com.boardbooker.dto.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RoomCreateRequest {

    @NotBlank(message = "Название помещения обязательно")
    @Size(max = 50, message = "Название не должно превышать 50 символов")
    private String name;

    @NotNull(message = "Вместимость обязательна")
    @Min(value = 1, message = "Вместимость должна быть больше 0")
    private Integer capacity;

    private String description;
}


