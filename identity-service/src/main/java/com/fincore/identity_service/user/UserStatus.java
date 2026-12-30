package com.fincore.identity_service.user;

/**
 * Represents the lifecycle state of an identity account.
 *
 * An enum makes account-control rules explicit and easier to explain than
 * several unrelated boolean flags.
 */
public enum UserStatus {
	PENDING,
	ACTIVE,
	LOCKED,
	DISABLED
}
