package com.auth_app.security;

import com.auth_app.dto.LoginRequest;
import com.auth_app.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class UserDetailImpl implements UserDetails {

    private final Long userId;

    private final String username;

    @JsonIgnore
    private final String password;

    private final String email;

    private final List<GrantedAuthority> authorities;

    public static UserDetailImpl buildUserDetail(User user) {

        GrantedAuthority authority =
                new SimpleGrantedAuthority(
                        user.getRole().getRoleName()
                );

        return new UserDetailImpl(
                user.getUserId(),
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                List.of(authority)
        );
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
