package com.fincore.identity_service.dto.auth;

import jakarta.validation.constraints.NotBlank;

/** Request body for revoking a refresh token. */
public record LogoutRequest(@NotBlank String refreshToken) {
}
