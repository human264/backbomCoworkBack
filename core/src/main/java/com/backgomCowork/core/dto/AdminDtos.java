package com.backgomCowork.core.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class AdminDtos {
    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record AdminView(UUID id, String email) {}

    public record TokenResponse(
            String tokenType,
            String accessToken,
            long expiresInSeconds,
            AdminView admin
    ) {}
}
