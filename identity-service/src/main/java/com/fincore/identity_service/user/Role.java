package com.fincore.identity_service.user;

/**
 * Defines the fixed authorization roles supported by FinCore.
 *
 * The enum provides a type-safe role list. Public registration uses only
 * CUSTOMER; privileged roles require controlled server-side provisioning.
 */
public enum Role {
	CUSTOMER,
	BANK_EMPLOYEE,
	ADMIN,
	SUPER_ADMIN
}
