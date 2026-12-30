package com.fincore.identity_service.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Request body for email and password authentication. */
public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
}
