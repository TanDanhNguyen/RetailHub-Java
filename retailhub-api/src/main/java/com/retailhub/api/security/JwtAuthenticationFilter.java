package com.retailhub.api.security;

import com.retailhub.api.exception.ApiErrorResponseWriter;
import com.retailhub.application.dto.authentication.AuthenticatedUser;
import com.retailhub.application.security.AccessTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AccessTokenProvider accessTokenProvider;

    private final ApiErrorResponseWriter apiErrorResponseWriter;

    public JwtAuthenticationFilter(
            AccessTokenProvider accessTokenProvider,
            ApiErrorResponseWriter apiErrorResponseWriter
    ) {
        this.accessTokenProvider = accessTokenProvider;
        this.apiErrorResponseWriter = apiErrorResponseWriter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader == null) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!authorizationHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();

        if (token.isBlank() || !accessTokenProvider.validateToken(token)) {
            SecurityContextHolder.clearContext();

            apiErrorResponseWriter.write(
                    request,
                    response,
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired access token"
            );
            return;
        }

        try {
            AuthenticatedUser user = accessTokenProvider.getAuthenticatedUser(token);

            List<SimpleGrantedAuthority> authorities = user.roles().stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            authorities
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (RuntimeException exception) {
        SecurityContextHolder.clearContext();

        apiErrorResponseWriter.write(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Invalid access token"
        );
        return;
    }

        filterChain.doFilter(request, response);
    }

}