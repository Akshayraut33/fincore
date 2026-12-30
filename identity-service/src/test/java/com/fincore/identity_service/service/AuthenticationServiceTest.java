package com.fincore.identity_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fincore.identity_service.dto.auth.RegisterRequest;
import com.fincore.identity_service.dto.user.UserProfileResponse;
import com.fincore.identity_service.repository.UserRepository;
import com.fincore.identity_service.security.JwtService;
import com.fincore.identity_service.user.Role;
import com.fincore.identity_service.user.User;

/** Unit tests for registration rules without starting Spring or connecting to PostgreSQL. */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private AuthenticationManager authenticationManager;

	@Mock
	private JwtService jwtService;

	@Mock
	private RefreshTokenService refreshTokenService;

	@InjectMocks
	private AuthenticationService authenticationService;

	@Test
	void registerNormalizesEmailHashesPasswordAndAssignsCustomerRole() {
		when(userRepository.existsByEmail("customer@example.com")).thenReturn(false);
		when(passwordEncoder.encode("plain-password")).thenReturn("bcrypt-hash");
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		UserProfileResponse response = authenticationService.register(
				new RegisterRequest(" Customer@Example.com ", "plain-password"));

		assertThat(response.email()).isEqualTo("customer@example.com");
		assertThat(response.role()).isEqualTo(Role.CUSTOMER);
		verify(passwordEncoder).encode("plain-password");
		verify(userRepository).save(any(User.class));
	}

	@Test
	void duplicateEmailIsRejectedBeforePasswordHashing() {
		when(userRepository.existsByEmail("customer@example.com")).thenReturn(true);

		org.assertj.core.api.Assertions.assertThatThrownBy(() -> authenticationService.register(
				new RegisterRequest("customer@example.com", "plain-password")))
				.isInstanceOf(com.fincore.identity_service.exception.IdentityException.class)
				.hasMessage("Email is already registered");

		verify(passwordEncoder, org.mockito.Mockito.never()).encode(any(String.class));
	}
}
