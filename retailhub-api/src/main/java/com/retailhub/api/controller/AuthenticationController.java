
package com.retailhub.api.controller;

import com.retailhub.api.dto.request.authentication.LoginApiRequest;
import com.retailhub.api.dto.request.authentication.RefreshTokenApiRequest;
import com.retailhub.api.dto.response.authentication.AuthenticationApiResponse;
import com.retailhub.api.dto.response.authentication.CurrentUserApiResponse;
import com.retailhub.application.dto.authentication.AuthenticatedUser;
import com.retailhub.application.dto.authentication.LoginRequest;
import com.retailhub.application.dto.authentication.LoginResponse;
import com.retailhub.application.dto.authentication.RefreshTokenRequest;
import com.retailhub.application.service.AuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(
            AuthenticationService authenticationService
    ) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationApiResponse> login(
            @Valid @RequestBody LoginApiRequest request
    ) {
        LoginResponse response = authenticationService.login(
                new LoginRequest(
                        request.usernameOrEmail(),
                        request.password()
                )
        );

        return ResponseEntity.ok(toAuthenticationResponse(response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationApiResponse> refresh(
            @Valid @RequestBody RefreshTokenApiRequest request
    ) {
        LoginResponse response = authenticationService.refresh(
                new RefreshTokenRequest(request.refreshToken())
        );

        return ResponseEntity.ok(toAuthenticationResponse(response));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenApiRequest request
    ) {
        authenticationService.logout(
                new RefreshTokenRequest(request.refreshToken())
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserApiResponse> getCurrentUser(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        CurrentUserApiResponse response = new CurrentUserApiResponse(
                user.userId(),
                user.username(),
                user.email(),
                user.fullName(),
                user.roles()
        );

        return ResponseEntity.ok(response);
    }

    private AuthenticationApiResponse toAuthenticationResponse(
            LoginResponse response
    ) {
        return new AuthenticationApiResponse(
                response.accessToken(),
                response.refreshToken(),
                response.tokenType(),
                response.expiresIn()
        );
    }
}
