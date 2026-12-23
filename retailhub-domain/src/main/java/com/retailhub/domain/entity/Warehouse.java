package com.retailhub.domain.entity;

public class Warehouse extends BaseEntity {

    private String code;
    private String name;
    private String address;
    private boolean active;

    protected Warehouse() {
    }

    public Warehouse(String code, String name, String address) {
        this(null, code, name, address);
    }

    private Warehouse(
            Long id,
            String code,
            String name,
            String address
    ) {
        super(id);

        this.code = validateRequiredText(code, "Warehouse code");
        this.name = validateRequiredText(name, "Warehouse name");
        this.address = normalizeAddress(address);
        this.active = true;
    }

    public static Warehouse reconstitute(
            Long id,
            String code,
            String name,
            String address,
            boolean active
    ) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Warehouse ID must be greater than zero"
            );
        }

        Warehouse warehouse = new Warehouse(
                id, code, name, address
        );

        warehouse.active = active;

        return warehouse;
    }

    public void updateDetails(String name, String address) {
        this.name = validateRequiredText(name, "Warehouse name");
        this.address = normalizeAddress(address);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private String validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank"
            );
        }

        return value.trim();
    }

    private String normalizeAddress(String address) {
        if (address == null || address.isBlank()) {
            return null;
        }

        return address.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public boolean isActive() {
        return active;
    }
}