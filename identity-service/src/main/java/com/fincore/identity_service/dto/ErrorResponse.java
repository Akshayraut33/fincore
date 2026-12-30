package com.fincore.identity_service.dto;

import java.time.Instant;

/** Consistent error response returned by the REST API. */
public record ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
}
