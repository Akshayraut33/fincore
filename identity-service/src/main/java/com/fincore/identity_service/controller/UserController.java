package com.fincore.identity_service.controller;

import java.security.Principal;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fincore.identity_service.dto.user.ChangePasswordRequest;
import com.fincore.identity_service.dto.user.UserProfileResponse;
import com.fincore.identity_service.service.AuthenticationService;

/** REST endpoints for the currently authenticated user's profile and password. */
@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

	private final AuthenticationService authenticationService;

	public UserController(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}

	@GetMapping
	public UserProfileResponse profile(Principal principal) {
		return authenticationService.profile(principal.getName());
	}

	@PutMapping("/password")
	public ResponseEntity<Void> changePassword(Principal principal,
			@Valid @RequestBody ChangePasswordRequest request) {
		authenticationService.changePassword(principal.getName(), request);
		return ResponseEntity.noContent().build();
	}
}
