package com.fincore.identity_service.security;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.fincore.identity_service.user.User;

/** Creates signed short-lived JWT access tokens using Spring Security JOSE support. */
@Service
public class JwtService {

	private final JwtEncoder jwtEncoder;
	private final Duration accessTokenTtl;

	public JwtService(JwtEncoder jwtEncoder,
			@Value("${security.jwt.access-token-ttl:PT15M}") Duration accessTokenTtl) {
		this.jwtEncoder = jwtEncoder;
		this.accessTokenTtl = accessTokenTtl;
	}

	public String generateAccessToken(User user) {
		Instant issuedAt = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(user.getEmail())
				.issuedAt(issuedAt)
				.expiresAt(issuedAt.plus(accessTokenTtl))
				.claim("roles", List.of("ROLE_" + user.getRole().name()))
				.build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	public long getAccessTokenTtlSeconds() {
		return accessTokenTtl.toSeconds();
	}

	public static SecretKey secretKey(String base64Secret) {
		byte[] decoded = Base64.getDecoder().decode(base64Secret);
		if (decoded.length < 32) {
			throw new IllegalArgumentException("JWT_SECRET must decode to at least 256 bits");
		}
		return new SecretKeySpec(decoded, "HmacSHA256");
	}
}
