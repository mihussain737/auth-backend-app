package com.auth_app.security.jwt;

import com.auth_app.exception.JwtAuthenticationException;
import com.auth_app.security.AuthenticationEntryPointImpl;
import com.auth_app.service.impl.TokenBlackListService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    private final UserDetailsService userDetailsService;

    private final AuthenticationEntryPointImpl authenticationEntryPoint;

    @Autowired
    private TokenBlackListService tokenBlacklistService;

    @Override
    protected void doFilterInternal( HttpServletRequest request, HttpServletResponse response,FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null ||!authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        String token = authHeader.substring(7);
        if (tokenBlacklistService.isTokenBlacklisted(token)) {
            SecurityContextHolder.clearContext();
            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
            );
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"Token has been revoked. Please login again.\"}"
            );
            return;
        }
        try {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username == null || username.isBlank()) {
                throw new JwtAuthenticationException(
                        "INVALID_TOKEN",
                        "Invalid access token"
                );
            }
            if (SecurityContextHolder.getContext() .getAuthentication() == null) {
                UserDetails userDetails =userDetailsService.loadUserByUsername(username);
                if (!userDetails.isEnabled() || !userDetails.isAccountNonLocked() || !userDetails.isAccountNonExpired()  || !userDetails.isCredentialsNonExpired()) {
                    throw new JwtAuthenticationException(  "ACCOUNT_UNAVAILABLE","User account is unavailable");
                }

                UsernamePasswordAuthenticationToken authentication =new UsernamePasswordAuthenticationToken(userDetails,null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource()  .buildDetails(request) );

                SecurityContext context =SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
            }
        } catch (ExpiredJwtException e) {
            handleError( request,response,"TOKEN_EXPIRED","Your access token has expired");
            return;
        } catch (JwtException | IllegalArgumentException e) {
            handleError( request, response,"INVALID_TOKEN","Invalid access token");
            return;
        } catch (UsernameNotFoundException e) {
            handleError( request, response,"INVALID_TOKEN","Invalid access token");
            return;
        } catch (JwtAuthenticationException e) {
            SecurityContextHolder.clearContext();
            authenticationEntryPoint.commence( request,response,e);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response, String code,String message) throws IOException {
        SecurityContextHolder.clearContext();
        authenticationEntryPoint.commence( request,response,new JwtAuthenticationException(code, message));
    }

    @Override
    protected boolean shouldNotFilter( HttpServletRequest request) {
        String path = request.getServletPath();
        return "POST".equals(request.getMethod()) && ("/api/auth/login".equals(path) ||"/api/auth/register".equals(path));
    }
}