package com.fincore.identity_service.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fincore.identity_service.dto.admin.ProvisionUserRequest;
import com.fincore.identity_service.dto.admin.UpdateUserStatusRequest;
import com.fincore.identity_service.dto.user.UserProfileResponse;
import com.fincore.identity_service.service.AdminUserService;

/** Administrative endpoints protected by role-based method authorization. */
@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {

	private final AdminUserService adminUserService;

	public AdminUserController(AdminUserService adminUserService) {
		this.adminUserService = adminUserService;
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
	public ResponseEntity<UserProfileResponse> provision(Authentication authentication,
			@Valid @RequestBody ProvisionUserRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(adminUserService.provision(authentication, request));
	}

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
	public UserProfileResponse changeStatus(@PathVariable UUID id,
			@Valid @RequestBody UpdateUserStatusRequest request) {
		return adminUserService.changeStatus(id, request);
	}
}
