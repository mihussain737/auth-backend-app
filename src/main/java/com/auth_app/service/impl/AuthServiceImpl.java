package com.auth_app.service.impl;

import com.auth_app.dto.LoginRequest;
import com.auth_app.dto.LoginResponse;
import com.auth_app.dto.RegisterRequest;
import com.auth_app.dto.UserResponse;
import com.auth_app.entity.Role;
import com.auth_app.entity.User;
import com.auth_app.exception.ResourceAlreadyExistException;
import com.auth_app.repository.RoleRepository;
import com.auth_app.repository.UserRepository;
import com.auth_app.security.UserDetailImpl;
import com.auth_app.security.jwt.JwtUtils;
import com.auth_app.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );

        UserDetailImpl userDetails =
                (UserDetailImpl) authentication.getPrincipal();

        String token = jwtUtils.generateJwtToken(userDetails);

        return new LoginResponse(
                userDetails.getUsername(),
                userDetails.getEmail(),
                userDetails.getAuthorities()
                        .iterator().next().getAuthority(),
                token,
                jwtUtils.getExpirationDate(token),
                "Bearer"
        );
    }


    @Transactional
    public UserResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(
                request.getUsername())) {

            throw new ResourceAlreadyExistException(
                    "Username already exists","Username"
            );
        }

        if (userRepository.existsByEmail(
                request.getEmail())) {

            throw new ResourceAlreadyExistException(
                    "Email already exists","Email"
            );
        }

        Role role = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() ->
                        new IllegalStateException("Default role not found")
                );

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(role);

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getMobile(),
                savedUser.getRole().getRoleName()
        );
    }
}
