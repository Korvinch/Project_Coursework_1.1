package com.boardbooker.dto.category;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryUpdateRequest {

    @Size(max = 100, message = "Название не должно превышать 100 символов")
    private String name;

    private String description;
}


