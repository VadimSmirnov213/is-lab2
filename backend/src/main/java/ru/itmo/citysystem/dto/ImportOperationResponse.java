package ru.itmo.citysystem.dto;

import java.time.ZonedDateTime;
import ru.itmo.citysystem.domain.ImportStatus;

public record ImportOperationResponse(
        Long id,
        ImportStatus status,
        String username,
        Integer addedCount,
        String errorMessage,
        ZonedDateTime createdAt
) {
}
