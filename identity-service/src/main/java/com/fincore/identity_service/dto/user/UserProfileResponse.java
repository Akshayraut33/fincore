package com.fincore.identity_service.dto.user;

import java.time.Instant;
import java.util.UUID;

import com.fincore.identity_service.user.Role;
import com.fincore.identity_service.user.UserStatus;

/** Safe user profile response that intentionally excludes the password hash. */
public record UserProfileResponse(
		UUID id,
		String email,
		Role role,
		UserStatus status,
		Instant createdAt,
		Instant updatedAt) {
}
