package com.retailhub.domain.entity;

public class Category extends BaseEntity {

    private String name;
    private String description;
    private boolean active;

    protected Category() {
    }


    public Category(String name, String description) {
        this(null, name, description);
    }

    private Category(Long id, String name, String description) {
        super(id);

        this.name = validateName(name);
        this.description = normalizeDescription(description);
        this.active = true;
    }

    public static Category reconstitute(
            Long id,
            String name,
            String description,
            boolean active
    ) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than zero"
            );
        }

        Category category = new Category(id, name, description);
        category.active = active;

        return category;
    }

    private String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Category name must not be blank"
            );
        }

        return name.trim();
    }

    private String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }

    public void updateDetails(String name, String description) {
        this.name = validateName(name);
        this.description = normalizeDescription(description);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }
}
