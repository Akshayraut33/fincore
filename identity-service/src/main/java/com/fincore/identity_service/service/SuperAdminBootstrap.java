package com.fincore.identity_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.fincore.identity_service.repository.UserRepository;
import com.fincore.identity_service.user.Role;
import com.fincore.identity_service.user.User;

/** Performs an optional one-time SUPER_ADMIN bootstrap from environment-provided credentials. */
@Component
public class SuperAdminBootstrap implements CommandLineRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final boolean enabled;
	private final String email;
	private final String password;

	public SuperAdminBootstrap(UserRepository userRepository, PasswordEncoder passwordEncoder,
			@Value("${identity.bootstrap.super-admin.enabled:false}") boolean enabled,
			@Value("${identity.bootstrap.super-admin.email:}") String email,
			@Value("${identity.bootstrap.super-admin.password:}") String password) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.enabled = enabled;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(String... args) {
		if (!enabled || userRepository.existsByRole(Role.SUPER_ADMIN)) {
			return;
		}
		if (email.isBlank() || password.isBlank()) {
			throw new IllegalStateException("Super-admin bootstrap requires environment credentials");
		}
		User user = new User(email, passwordEncoder.encode(password));
		user.changeRole(Role.SUPER_ADMIN);
		userRepository.save(user);
	}
}
