package com.retailhub.application.security;

public interface RefreshTokenGenerator {

    String generate();

    String hash(String rawToken);
}