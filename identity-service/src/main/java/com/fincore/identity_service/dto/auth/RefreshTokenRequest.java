package com.fincore.identity_service.dto.auth;

import jakarta.validation.constraints.NotBlank;

/** Request body for exchanging a refresh token for new tokens. */
public record RefreshTokenRequest(@NotBlank String refreshToken) {
}
