package com.auth_app.security;

import com.auth_app.dto.ErrorResponse;
import com.auth_app.exception.JwtAuthenticationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class AuthenticationEntryPointImpl
        implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException)
            throws IOException {

//        String code = "UNAUTHORIZED";
//        String message = "Authentication is required";

//        if (authException instanceof JwtAuthenticationException ex) {
//            code = ex.getCode();
//            message = ex.getMessage();
//        }
//
//        response.setStatus(
//                HttpServletResponse.SC_UNAUTHORIZED
//        );
//
//        response.setContentType(
//                MediaType.APPLICATION_JSON_VALUE
//        );

        String code = "UNAUTHORIZED";
        String message = "Authentication is required";

        if (authException instanceof JwtAuthenticationException ex) {

            code = ex.getCode();
            message = ex.getMessage();

        } else if (authException instanceof BadCredentialsException) {

            code = "INVALID_CREDENTIALS";
            message = "Incorrect username or password";

        } else if (authException instanceof DisabledException) {

            code = "ACCOUNT_DISABLED";
            message = "Your account is disabled";

        } else if (authException instanceof LockedException) {

            code = "ACCOUNT_LOCKED";
            message = "Your account is locked";

        } else if (authException instanceof AccountExpiredException) {

            code = "ACCOUNT_EXPIRED";
            message = "Your account has expired";

        } else if (authException instanceof CredentialsExpiredException) {

            code = "CREDENTIALS_EXPIRED";
            message = "Your password has expired";
        }

        response.setCharacterEncoding("UTF-8");

        response.setHeader("WWW-Authenticate", "Bearer");

        ErrorResponse errorResponse = new ErrorResponse(
                Instant.now(),
                HttpServletResponse.SC_UNAUTHORIZED,
                "Unauthorized",
                code,
                message,
                request.getRequestURI()
        );

        objectMapper.writeValue(
                response.getOutputStream(),
                errorResponse
        );
    }
}
