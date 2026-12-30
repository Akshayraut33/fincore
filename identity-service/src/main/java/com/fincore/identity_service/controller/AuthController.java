package com.fincore.identity_service.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fincore.identity_service.dto.auth.AuthenticationResponse;
import com.fincore.identity_service.dto.auth.LoginRequest;
import com.fincore.identity_service.dto.auth.LogoutRequest;
import com.fincore.identity_service.dto.auth.RefreshTokenRequest;
import com.fincore.identity_service.dto.auth.RegisterRequest;
import com.fincore.identity_service.dto.user.UserProfileResponse;
import com.fincore.identity_service.service.AuthenticationService;

/** REST endpoints for registration, login, token rotation, and logout. */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final AuthenticationService authenticationService;

	public AuthController(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}

	@PostMapping("/register")
	public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authenticationService.register(request));
	}

	@PostMapping("/login")
	public AuthenticationResponse login(@Valid @RequestBody LoginRequest request) {
		return authenticationService.login(request);
	}

	@PostMapping("/refresh")
	public AuthenticationResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
		return authenticationService.refresh(request);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
		authenticationService.logout(request.refreshToken());
		return ResponseEntity.noContent().build();
	}
}
