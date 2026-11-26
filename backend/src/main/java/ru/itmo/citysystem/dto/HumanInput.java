package ru.itmo.citysystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record HumanInput(
        @NotBlank(message = "Governor name is required") @Size(max = 255) String name,
        @Positive(message = "Governor age must be greater than 0") int age,
        @Positive(message = "Governor height must be greater than 0") Double height
) {
}

