package com.fincore.identity_service.exception;

import org.springframework.http.HttpStatus;

/** Simple application exception carrying the HTTP status for a known API error. */
public class IdentityException extends RuntimeException {

	private final HttpStatus status;

	public IdentityException(HttpStatus status, String message) {
		super(message);
		this.status = status;
	}

	public HttpStatus getStatus() {
		return status;
	}
}
