package com.boardbooker.dto.registration;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegistrationUpdateRequest {

    @NotNull(message = "Количество мест обязательно")
    @Min(value = 1, message = "Количество мест должно быть больше 0")
    private Integer seatsReserve;
}


