package com.dorm.dorm.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record BuildingRequest(
        @NotBlank(message = "name is required")
        String name,

        @Min(value = 1, message = "floors must be at least 1")
        @Max(value = 20, message = "floors must be at most 20")
        int floors
) {
}
