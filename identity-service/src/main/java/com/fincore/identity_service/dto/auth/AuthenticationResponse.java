package com.fincore.identity_service.dto.auth;

/** Response containing short-lived access and revocable refresh tokens. */
public record AuthenticationResponse(String accessToken, String refreshToken, long accessTokenExpiresInSeconds) {
}
