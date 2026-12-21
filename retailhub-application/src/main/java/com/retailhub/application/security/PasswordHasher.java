package com.retailhub.application.security;

public interface PasswordHasher {

    boolean matches(String rawPassword, String passwordHash);

    String hash(String rawPassword);
}