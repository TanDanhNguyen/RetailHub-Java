package com.retailhub.domain.entity;

import java.util.Locale;

public class Role extends BaseEntity {

    private String name;
    private String description;

    protected Role() {
        super();
    }

    public Role(String name, String description) {
        super();

        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    private Role(
            Long id,
            String name,
            String description
    ) {
        super(id);

        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    public static Role reconstitute(
            Long id,
            String name,
            String description
    ) {
        return new Role(id, name, description);
    }

    public void updateDetails(
            String name,
            String description
    ) {
        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Role name must not be blank"
            );
        }

        String normalized = name.trim()
                .toUpperCase(Locale.ROOT);

        if (normalized.length() > 50) {
            throw new IllegalArgumentException(
                    "Role name must not exceed 50 characters"
            );
        }

        if (!normalized.matches("[A-Z][A-Z0-9_]*")) {
            throw new IllegalArgumentException(
                    "Role name contains invalid characters"
            );
        }

        return normalized;
    }

    private static String normalizeDescription(
            String description
    ) {
        if (description == null || description.isBlank()) {
            return null;
        }

        String normalized = description.trim();

        if (normalized.length() > 255) {
            throw new IllegalArgumentException(
                    "Role description must not exceed 255 characters"
            );
        }

        return normalized;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
