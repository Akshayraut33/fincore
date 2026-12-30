package com.fincore.identity_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the Identity Service. {@link SpringBootApplication} combines component scanning,
 * auto-configuration and Spring Boot configuration. The main method is the standard Java
 * entry point used by Spring Boot. In interviews, explain that Spring creates the application
 * context and wires the discovered beans from this entry point.
 */
@SpringBootApplication
public class IdentityServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdentityServiceApplication.class, args);
	}

}
