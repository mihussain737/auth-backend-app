package com.auth_app.dto;

import com.auth_app.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class UserResponse {

    private String username;
    private String email;
    private String mobile;
    private String roleName;
}
