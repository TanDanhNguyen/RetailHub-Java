package com.retailhub.domain.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void shouldCreateRoleWithValidData() {
        Role role = new Role(
                "admin",
                "System administrator"
        );

        assertEquals("ADMIN", role.getName());
        assertEquals(
                "System administrator",
                role.getDescription()
        );
        assertFalse(role.isPersisted());
    }

    @Test
    void shouldNormalizeRoleName() {
        Role role = new Role(
                "  manager  ",
                null
        );

        assertEquals("MANAGER", role.getName());
    }

    @Test
    void shouldNormalizeBlankDescriptionToNull() {
        Role role = new Role(
                "STAFF",
                "   "
        );

        assertNull(role.getDescription());
    }

    @Test
    void shouldReconstitutePersistedRole() {
        Role role = Role.reconstitute(
                1L,
                "ADMIN",
                "System administrator"
        );

        assertEquals(1L, role.getId());
        assertTrue(role.isPersisted());
    }

    @Test
    void shouldUpdateRoleDetails() {
        Role role = new Role(
                "STAFF",
                "Staff member"
        );

        role.updateDetails(
                "MANAGER",
                "Store manager"
        );

        assertEquals("MANAGER", role.getName());
        assertEquals("Store manager", role.getDescription());
    }

    @Test
    void shouldRejectBlankRoleName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Role(" ", "Description")
        );
    }

    @Test
    void shouldRejectRoleNameExceedingMaxLength() {
        String longName = "A".repeat(51);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Role(longName, "Description")
        );
    }

    @Test
    void shouldRejectInvalidRoleNameCharacters() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Role("ADMIN-USER", "Description")
        );
    }

    @Test
    void shouldRejectDescriptionExceedingMaxLength() {
        String longDescription = "A".repeat(256);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Role("ADMIN", longDescription)
        );
    }

    @Test
    void shouldAllowUpdatingRoleDetailsWithNullDescription() {
        Role role = new Role(
                "STAFF",
                "Staff member"
        );

        role.updateDetails("ADMIN", null);

        assertEquals("ADMIN", role.getName());
        assertNull(role.getDescription());
    }
}