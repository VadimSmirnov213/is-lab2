package ru.itmo.citysystem.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {
}
