package com.boardbooker.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegisterRequest {

    @NotBlank(message = "Номер телефона обязателен")
    @Pattern(regexp = "^\\+375(25|29|33|44)\\d{7}$", message = "Номер телефона должен быть в формате +375XXXXXXXXX")
    private String phoneNumber;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
    private String password;

    @NotBlank(message = "ФИО обязательно")
    @Size(max = 100, message = "ФИО не должно превышать 100 символов")
    private String fullName;

    private LocalDate birthDate;
}