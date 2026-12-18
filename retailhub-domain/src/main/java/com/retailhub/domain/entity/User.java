package com.retailhub.domain.entity;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public class User extends BaseEntity {

    private String username;
    private String email;
    private String passwordHash;
    private String fullName;
    private boolean active;

    private final Set<Role> roles = new LinkedHashSet<>();

    protected User() {
        super();
    }

    public User(
            String username,
            String email,
            String passwordHash,
            String fullName
    ) {
        super();

        this.username = validateUsername(username);
        this.email = validateEmail(email);
        this.passwordHash = validatePasswordHash(passwordHash);
        this.fullName = validateFullName(fullName);
        this.active = true;
    }

    private User(
            Long id,
            String username,
            String email,
            String passwordHash,
            String fullName,
            boolean active,
            Set<Role> roles
    ) {
        super(id);

        this.username = validateUsername(username);
        this.email = validateEmail(email);
        this.passwordHash = validatePasswordHash(passwordHash);
        this.fullName = validateFullName(fullName);
        this.active = active;

        if (roles != null) {
            roles.forEach(this::assignRole);
        }
    }

    public static User reconstitute(
            Long id,
            String username,
            String email,
            String passwordHash,
            String fullName,
            boolean active,
            Set<Role> roles
    ) {
        return new User(
                id,
                username,
                email,
                passwordHash,
                fullName,
                active,
                roles
        );
    }

    // =========================
    // Profile
    // =========================

    public void updateProfile(
            String username,
            String email,
            String fullName
    ) {
        this.username = validateUsername(username);
        this.email = validateEmail(email);
        this.fullName = validateFullName(fullName);
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = validatePasswordHash(passwordHash);
    }

    // =========================
    // Account Status
    // =========================

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    // =========================
    // Role Management
    // =========================

    public void assignRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException(
                    "Role must not be null"
            );
        }

        if (!role.isPersisted()) {
            throw new IllegalArgumentException(
                    "Role must be persisted before assignment"
            );
        }

        roles.add(role);
    }

    public void removeRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException(
                    "Role must not be null"
            );
        }

        roles.remove(role);
    }

    public boolean hasRole(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            return false;
        }

        String normalized = roleName.trim()
                .toUpperCase(Locale.ROOT);

        return roles.stream()
                .anyMatch(role -> role.getName().equals(normalized));
    }

    // =========================
    // Validation
    // =========================

    private static String validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username must not be blank"
            );
        }

        String normalized = username.trim()
                .toLowerCase(Locale.ROOT);

        if (normalized.length() < 3 || normalized.length() > 50) {
            throw new IllegalArgumentException(
                    "Username must be between 3 and 50 characters"
            );
        }

        if (!normalized.matches("[a-z0-9._-]+")) {
            throw new IllegalArgumentException(
                    "Username contains invalid characters"
            );
        }

        return normalized;
    }

    private static String validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email must not be blank"
            );
        }

        String normalized = email.trim()
                .toLowerCase(Locale.ROOT);

        if (normalized.length() > 255
                || !normalized.matches(
                "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$"
        ) && !normalized.matches(
                "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$"
        )) {
            throw new IllegalArgumentException(
                    "Email format is invalid"
            );
        }

        return normalized;
    }

    private static String validatePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash must not be blank"
            );
        }

        String normalized = passwordHash.trim();

        if (normalized.length() > 255) {
            throw new IllegalArgumentException(
                    "Password hash must not exceed 255 characters"
            );
        }

        return normalized;
    }

    private static String validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name must not be blank"
            );
        }

        String normalized = fullName.trim();

        if (normalized.length() > 150) {
            throw new IllegalArgumentException(
                    "Full name must not exceed 150 characters"
            );
        }

        return normalized;
    }

    // =========================
    // Getters
    // =========================

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean isActive() {
        return active;
    }

    public Set<Role> getRoles() {
        return Collections.unmodifiableSet(roles);
    }
}