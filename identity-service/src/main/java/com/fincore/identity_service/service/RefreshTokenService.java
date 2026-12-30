package com.fincore.identity_service.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fincore.identity_service.entity.RefreshToken;
import com.fincore.identity_service.exception.IdentityException;
import com.fincore.identity_service.repository.RefreshTokenRepository;
import com.fincore.identity_service.user.User;
import com.fincore.identity_service.user.UserStatus;

import org.springframework.http.HttpStatus;

/** Generates, validates, rotates, and revokes hashed refresh tokens. */
@Service
public class RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;
	private final Duration refreshTokenTtl;
	private final SecureRandom secureRandom = new SecureRandom();

	public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
			@Value("${security.jwt.refresh-token-ttl:P7D}") Duration refreshTokenTtl) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.refreshTokenTtl = refreshTokenTtl;
	}

	public String create(User user) {
		byte[] bytes = new byte[32];
		secureRandom.nextBytes(bytes);
		String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		RefreshToken token = new RefreshToken(user, hash(rawToken), Instant.now().plus(refreshTokenTtl));
		refreshTokenRepository.save(token);
		return rawToken;
	}

	public User validateAndRevoke(String rawToken) {
		RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawToken))
				.orElseThrow(() -> new IdentityException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token"));
		if (token.isExpired(Instant.now()) || token.isRevoked()) {
			throw new IdentityException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
		}
		User user = token.getUser();
		if (user.getStatus() != UserStatus.ACTIVE) {
			throw new IdentityException(HttpStatus.UNAUTHORIZED, "User account is not active");
		}
		token.revoke();
		refreshTokenRepository.save(token);
		return user;
	}

	public void revoke(String rawToken) {
		refreshTokenRepository.findByTokenHash(hash(rawToken)).ifPresent(token -> {
			token.revoke();
			refreshTokenRepository.save(token);
		});
	}

	private String hash(String rawToken) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(rawToken.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is not available", exception);
		}
	}
}
