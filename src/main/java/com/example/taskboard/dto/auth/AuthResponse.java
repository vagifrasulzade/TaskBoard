package com.example.taskboard.dto.auth;

public record AuthResponse(
        String token,
        String email,
        String fullname
) {
}
