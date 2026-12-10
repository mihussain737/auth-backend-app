package com.auth_app.exception;

import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

@Getter
public class JwtAuthenticationException
        extends AuthenticationException {

    private final String code;
    public JwtAuthenticationException( String code, String message) {
        super(message);
        this.code = code;
    }
}
