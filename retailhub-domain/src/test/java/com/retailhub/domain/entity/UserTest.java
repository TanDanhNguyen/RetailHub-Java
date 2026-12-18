package com.retailhub.domain.entity;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserWithValidData() {
        User user = new User(
                "NguyenVanA",
                "NguyenVanA@example.com",
                "$2a$12$hashedPassword",
                "Nguyen Van A"
        );

        assertEquals("nguyenvana", user.getUsername());
        assertEquals("nguyenvana@example.com", user.getEmail());
        assertEquals("$2a$12$hashedPassword", user.getPasswordHash());
        assertEquals("Nguyen Van A", user.getFullName());
        assertTrue(user.isActive());
        assertTrue(user.getRoles().isEmpty());
        assertFalse(user.isPersisted());
    }

    @Test
    void shouldRejectBlankUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        " ",
                        "user@example.com",
                        "hashedPassword",
                        "Test User"
                )
        );
    }

    @Test
    void shouldRejectInvalidUsernameCharacters() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        "user name",
                        "user@example.com",
                        "hashedPassword",
                        "Test User"
                )
        );
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        "testuser",
                        "invalid-email",
                        "hashedPassword",
                        "Test User"
                )
        );
    }

    @Test
    void shouldRejectBlankPasswordHash() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        "testuser",
                        "user@example.com",
                        " ",
                        "Test User"
                )
        );
    }

    @Test
    void shouldRejectBlankFullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new User(
                        "testuser",
                        "user@example.com",
                        "hashedPassword",
                        " "
                )
        );
    }

    @Test
    void shouldUpdateUserProfile() {
        User user = createUser();

        user.updateProfile(
                "newusername",
                "newemail@example.com",
                "New Full Name"
        );

        assertEquals("newusername", user.getUsername());
        assertEquals("newemail@example.com", user.getEmail());
        assertEquals("New Full Name", user.getFullName());
    }

    @Test
    void shouldChangePasswordHash() {
        User user = createUser();

        user.changePasswordHash("$2a$12$newHashedPassword");

        assertEquals(
                "$2a$12$newHashedPassword",
                user.getPasswordHash()
        );
    }

    @Test
    void shouldActivateAndDeactivateUser() {
        User user = createUser();

        user.deactivate();

        assertFalse(user.isActive());

        user.activate();

        assertTrue(user.isActive());
    }

    @Test
    void shouldReconstitutePersistedUser() {
        Role adminRole = Role.reconstitute(
                1L,
                "ADMIN",
                "System administrator"
        );

        User user = User.reconstitute(
                10L,
                "admin",
                "admin@example.com",
                "hashedPassword",
                "Administrator",
                true,
                Set.of(adminRole)
        );

        assertEquals(10L, user.getId());
        assertTrue(user.isPersisted());
        assertTrue(user.hasRole("ADMIN"));
    }

    @Test
    void shouldAssignPersistedRole() {
        User user = createUser();

        Role role = Role.reconstitute(
                1L,
                "STAFF",
                "Staff member"
        );

        user.assignRole(role);

        assertTrue(user.hasRole("STAFF"));
        assertEquals(1, user.getRoles().size());
    }

    @Test
    void shouldRejectAssigningNullRole() {
        User user = createUser();

        assertThrows(
                IllegalArgumentException.class,
                () -> user.assignRole(null)
        );
    }

    @Test
    void shouldRejectAssigningUnpersistedRole() {
        User user = createUser();

        Role role = new Role(
                "STAFF",
                "Staff member"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> user.assignRole(role)
        );
    }

    @Test
    void shouldNotAddDuplicateRole() {
        User user = createUser();

        Role role = Role.reconstitute(
                1L,
                "STAFF",
                "Staff member"
        );

        user.assignRole(role);
        user.assignRole(role);

        assertEquals(1, user.getRoles().size());
    }

    @Test
    void shouldRemoveAssignedRole() {
        User user = createUser();

        Role role = Role.reconstitute(
                1L,
                "STAFF",
                "Staff member"
        );

        user.assignRole(role);
        user.removeRole(role);

        assertFalse(user.hasRole("STAFF"));
    }

    @Test
    void shouldReturnFalseWhenCheckingNonExistingRole() {
        User user = createUser();

        assertFalse(user.hasRole("ADMIN"));
    }

    @Test
    void shouldPreventExternalModificationOfRoles() {
        User user = createUser();

        assertThrows(
                UnsupportedOperationException.class,
                () -> user.getRoles().add(
                        Role.reconstitute(
                                1L,
                                "ADMIN",
                                "System administrator"
                        )
                )
        );
    }

    private User createUser() {
        return new User(
                "testuser",
                "test@example.com",
                "hashedPassword",
                "Test User"
        );
    }
}