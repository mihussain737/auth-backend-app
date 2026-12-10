package com.auth_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data @NoArgsConstructor @AllArgsConstructor
public class LoginResponse {
    private String username;
    private String email;
    private String role;
    private String jwtToken;
    private Date tokenExpirationDate;
    private String tokenType;
}
