package com.fincore.identity_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fincore.identity_service.user.User;
import com.fincore.identity_service.user.Role;

/**
 * Provides database access for {@link User} entities.
 *
 * Extending {@link JpaRepository} gives standard CRUD operations without a
 * handwritten implementation. Spring Data creates the implementation at
 * runtime, and these method names become derived query methods. Optional
 * represents a result that may not exist, while existsByEmail performs a
 * lightweight existence check. No {@code @Repository} annotation is needed
 * because Spring Data detects repository interfaces automatically.
 */
public interface UserRepository extends JpaRepository<User, UUID> {

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByRole(Role role);
}
