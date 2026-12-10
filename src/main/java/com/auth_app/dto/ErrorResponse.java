package com.auth_app.dto;

import java.time.Instant;

public record ErrorResponse(Instant now, int scUnauthorized, String unauthorized, String code, String message,
                            String requestURI) {
}
