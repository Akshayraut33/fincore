package com.fincore.identity_service.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fincore.identity_service.dto.auth.AuthenticationResponse;
import com.fincore.identity_service.dto.auth.LoginRequest;
import com.fincore.identity_service.dto.auth.RegisterRequest;
import com.fincore.identity_service.dto.auth.RefreshTokenRequest;
import com.fincore.identity_service.dto.user.ChangePasswordRequest;
import com.fincore.identity_service.dto.user.UserProfileResponse;
import com.fincore.identity_service.exception.IdentityException;
import com.fincore.identity_service.repository.UserRepository;
import com.fincore.identity_service.security.JwtService;
import com.fincore.identity_service.user.User;

/** Contains registration, login, refresh, logout, profile, and password business rules. */
@Service
public class AuthenticationService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;

	public AuthenticationService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtService jwtService,
			RefreshTokenService refreshTokenService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.refreshTokenService = refreshTokenService;
	}

	@Transactional
	public UserProfileResponse register(RegisterRequest request) {
		String email = normalizeEmail(request.email());
		if (userRepository.existsByEmail(email)) {
			throw new IdentityException(HttpStatus.CONFLICT, "Email is already registered");
		}
		try {
			User user = userRepository.save(new User(email, passwordEncoder.encode(request.password())));
			return toProfile(user);
		} catch (DataIntegrityViolationException exception) {
			throw new IdentityException(HttpStatus.CONFLICT, "Email is already registered");
		}
	}

	public AuthenticationResponse login(LoginRequest request) {
		String email = normalizeEmail(request.email());
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
		} catch (AuthenticationException exception) {
			throw new IdentityException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
		}
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new IdentityException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
		return tokensFor(user);
	}

	@Transactional
	public AuthenticationResponse refresh(RefreshTokenRequest request) {
		User user = refreshTokenService.validateAndRevoke(request.refreshToken());
		return tokensFor(user);
	}

	@Transactional
	public void logout(String refreshToken) {
		refreshTokenService.revoke(refreshToken);
	}

	@Transactional
	public void changePassword(String email, ChangePasswordRequest request) {
		User user = findByEmail(email);
		if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
			throw new IdentityException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
		}
		user.replacePasswordHash(passwordEncoder.encode(request.newPassword()));
		userRepository.save(user);
	}

	public UserProfileResponse profile(String email) {
		return toProfile(findByEmail(email));
	}

	public User findByEmail(String email) {
		return userRepository.findByEmail(normalizeEmail(email))
				.orElseThrow(() -> new IdentityException(HttpStatus.NOT_FOUND, "User not found"));
	}

	private AuthenticationResponse tokensFor(User user) {
		return new AuthenticationResponse(jwtService.generateAccessToken(user),
				refreshTokenService.create(user), jwtService.getAccessTokenTtlSeconds());
	}

	private UserProfileResponse toProfile(User user) {
		return new UserProfileResponse(user.getId(), user.getEmail(), user.getRole(), user.getStatus(),
				user.getCreatedAt(), user.getUpdatedAt());
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
