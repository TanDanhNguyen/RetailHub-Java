package com.retailhub.application.service;

import com.retailhub.application.dto.authentication.LoginRequest;
import com.retailhub.application.dto.authentication.LoginResponse;
import com.retailhub.application.dto.authentication.RefreshTokenRequest;

public interface AuthenticationService {

    LoginResponse login(LoginRequest request);

    LoginResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);
}