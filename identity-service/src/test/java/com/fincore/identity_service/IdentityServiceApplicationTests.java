package com.fincore.identity_service;

import java.security.SecureRandom;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Verifies that the complete Spring application context can start with the local database. */
@SpringBootTest
class IdentityServiceApplicationTests {

	@DynamicPropertySource
	static void securityProperties(DynamicPropertyRegistry registry) {
		byte[] secret = new byte[32];
		new SecureRandom().nextBytes(secret);
		registry.add("security.jwt.secret", () -> Base64.getEncoder().encodeToString(secret));
	}

	@Test
	void contextLoads() {
	}

}
