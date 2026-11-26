package ru.itmo.citysystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CoordinateInput(
        @NotNull(message = "Coordinate X is required")
        @Min(value = -891, message = "Coordinate X must be greater than -892")
        Integer x,
        @NotNull(message = "Coordinate Y is required") Integer y
) {
}

