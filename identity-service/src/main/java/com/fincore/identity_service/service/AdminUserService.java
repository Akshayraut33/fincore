package com.fincore.identity_service.service;

import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fincore.identity_service.dto.admin.ProvisionUserRequest;
import com.fincore.identity_service.dto.admin.UpdateUserStatusRequest;
import com.fincore.identity_service.dto.user.UserProfileResponse;
import com.fincore.identity_service.exception.IdentityException;
import com.fincore.identity_service.repository.UserRepository;
import com.fincore.identity_service.user.Role;
import com.fincore.identity_service.user.User;

/** Applies server-side authorization rules for privileged user provisioning and status changes. */
@Service
public class AdminUserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationService authenticationService;

	public AdminUserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationService authenticationService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationService = authenticationService;
	}

	@Transactional
	public UserProfileResponse provision(Authentication actor, ProvisionUserRequest request) {
		Role actorRole = actorRole(actor);
		if (request.role() == Role.SUPER_ADMIN || (request.role() == Role.ADMIN && actorRole != Role.SUPER_ADMIN)) {
			throw new IdentityException(HttpStatus.FORBIDDEN, "You are not allowed to provision this role");
		}
		if (request.role() == Role.BANK_EMPLOYEE && actorRole != Role.ADMIN && actorRole != Role.SUPER_ADMIN) {
			throw new IdentityException(HttpStatus.FORBIDDEN, "You are not allowed to provision this role");
		}
		String email = request.email().trim().toLowerCase(Locale.ROOT);
		if (userRepository.existsByEmail(email)) {
			throw new IdentityException(HttpStatus.CONFLICT, "Email is already registered");
		}
		User user = new User(email, passwordEncoder.encode(request.password()));
		user.changeRole(request.role());
		return authenticationService.profile(userRepository.save(user).getEmail());
	}

	@Transactional
	public UserProfileResponse changeStatus(UUID id, UpdateUserStatusRequest request) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new IdentityException(HttpStatus.NOT_FOUND, "User not found"));
		user.changeStatus(request.status());
		return authenticationService.profile(user.getEmail());
	}

	private Role actorRole(Authentication actor) {
		return actor.getAuthorities().stream()
				.map(authority -> authority.getAuthority().replace("ROLE_", ""))
				.map(Role::valueOf)
				.findFirst()
				.orElseThrow(() -> new IdentityException(HttpStatus.FORBIDDEN, "No application role assigned"));
	}
}
