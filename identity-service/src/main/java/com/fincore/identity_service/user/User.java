package com.fincore.identity_service.user;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Represents a user in the Identity Service.
 *
 * Concepts used:
 *
 * @Entity - Maps the class to a database table.
 * @Id - Defines the primary key.
 * @GeneratedValue - Automatically generates UUID.
 * @Enumerated - Stores enum names in the database.
 * @PrePersist - Executes before inserting a record.
 * @PreUpdate - Executes before updating a record.
 *
 *            Password hashing and email validation are handled
 *            in the service layer.
 */

@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(nullable = false, length = 255)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private Role role = Role.CUSTOMER;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserStatus status = UserStatus.PENDING;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected User() {
		// Required by JPA.
	}

	public User(String email, String passwordHash) {
		this.email = normalizeEmail(email);
		this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
		this.role = Role.CUSTOMER;
		this.status = UserStatus.ACTIVE;
	}

	public void changeRole(Role role) {
		this.role = Objects.requireNonNull(role, "role must not be null");
	}

	public void changeStatus(UserStatus status) {
		this.status = Objects.requireNonNull(status, "status must not be null");
	}

	public void replacePasswordHash(String passwordHash) {
		this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
	}

	public UUID getId() {
		return id;
	}

	public String getEmail() {
		return email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public Role getRole() {
		return role;
	}

	public UserStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	private static String normalizeEmail(String email) {
		return Objects.requireNonNull(email, "email must not be null")
				.trim()
				.toLowerCase(Locale.ROOT);
	}

	// @PrePersist and @PreUpdate are JPA lifecycle callback annotations used to execute specific logic before persisting or updating an entity. In my FinCore project, I use them to automatically maintain creation and modification timestamps without writing repetitive code in the service layer.

	@PrePersist
	private void onCreate() {
		createdAt = Instant.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	private void onUpdate() {
		updatedAt = Instant.now();
	}
}
