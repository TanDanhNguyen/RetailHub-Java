package com.retailhub.application.exception;

public class RefreshTokenReuseException extends AuthenticationException {

    public RefreshTokenReuseException(String message) {
        super(message);
    }
}
