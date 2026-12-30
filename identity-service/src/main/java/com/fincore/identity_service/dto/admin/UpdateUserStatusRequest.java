package com.fincore.identity_service.dto.admin;

import com.fincore.identity_service.user.UserStatus;

import jakarta.validation.constraints.NotNull;

/** Request body for changing an account's status. */
public record UpdateUserStatusRequest(@NotNull UserStatus status) {
}
