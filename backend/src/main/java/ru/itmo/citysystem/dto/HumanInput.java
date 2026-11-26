package ru.itmo.citysystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record HumanInput(
        @NotBlank(message = "Governor name is required") String name,
        @Positive(message = "Governor age must be greater than 0") int age,
        @Positive(message = "Governor height must be greater than 0") Double height
) {
}

