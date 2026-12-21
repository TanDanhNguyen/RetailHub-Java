package com.retailhub.infrastructure.persistence.adapter;


import com.retailhub.application.port.output.repository.RoleRepository;
import com.retailhub.application.port.output.repository.UserRepository;
import com.retailhub.domain.entity.Role;
import com.retailhub.domain.entity.User;
import com.retailhub.infrastructure.InfrastructureTestApplication;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = InfrastructureTestApplication.class)
@ActiveProfiles("test")
@Transactional
class UserRepositoryAdapterIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveUserWithRolesAndFindByUsername() {
        // Arrange
        Role admin = findRole("ADMIN");
        Role staff = findRole("STAFF");

        User user = createUser();
        user.assignRole(admin);
        user.assignRole(staff);

        // Act
        User savedUser = userRepository.save(user);

        // Assert
        assertNotNull(savedUser.getId());
        assertEquals("integrationuser", savedUser.getUsername());
        assertEquals("integration@example.com", savedUser.getEmail());

        User foundUser = userRepository.findByUsername("integrationuser")
                .orElseThrow();

        assertEquals(savedUser.getId(), foundUser.getId());
        assertEquals(
                Set.of("ADMIN", "STAFF"),
                getRoleNames(foundUser)
        );
    }

    @Test
    void shouldFindUserByEmail() {
        // Arrange
        User savedUser = userRepository.save(createUser());

        // Act
        User foundUser = userRepository.findByEmail(
                "integration@example.com"
        ).orElseThrow();

        // Assert
        assertEquals(savedUser.getId(), foundUser.getId());
        assertEquals("integrationuser", foundUser.getUsername());
    }

    @Test
    void shouldSynchronizeUserRolesWhenUpdating() {
        // Arrange
        Role admin = findRole("ADMIN");
        Role manager = findRole("MANAGER");

        User user = createUser();
        user.assignRole(admin);
        user.assignRole(manager);

        User savedUser = userRepository.save(user);

        assertEquals(2, savedUser.getRoles().size());

        // Act: Remove MANAGER role
        savedUser.removeRole(manager);

        User updatedUser = userRepository.save(savedUser);

        // Assert
        User reloadedUser = userRepository.findById(
                updatedUser.getId()
        ).orElseThrow();

        assertEquals(
                Set.of("ADMIN"),
                getRoleNames(reloadedUser)
        );
    }

    @Test
    void shouldReturnAllSeededRoles() {
        // Act
        var roles = roleRepository.findAll();

        // Assert
        Set<String> roleNames = roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        assertTrue(roleNames.containsAll(
                Set.of("ADMIN", "MANAGER", "STAFF")
        ));
    }

    @Test
    void shouldDeleteUserAndCascadeUserRoles() {
        // Arrange
        User user = createUser();
        user.assignRole(findRole("STAFF"));

        User savedUser = userRepository.save(user);
        Long userId = savedUser.getId();

        // Ensure pending JPA changes are sent to database
        entityManager.flush();

        Integer roleCountBeforeDelete = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM dbo.user_roles WHERE user_id = ?",
                Integer.class,
                userId
        );

        assertEquals(1, roleCountBeforeDelete);

        // Act
        userRepository.deleteById(userId);

        // Ensure pending JPA changes are sent to database
        entityManager.flush();

        // Assert
        assertTrue(userRepository.findById(userId).isEmpty());

        Integer roleCountAfterDelete = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM dbo.user_roles WHERE user_id = ?",
                Integer.class,
                userId
        );

        assertEquals(0, roleCountAfterDelete);
    }

    private User createUser() {
        return new User(
                "integrationuser",
                "integration@example.com",
                "hashedPassword",
                "Integration User"
        );
    }

    private Role findRole(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new IllegalStateException(
                        "Seeded role not found: " + name
                ));
    }

    private Set<String> getRoleNames(User user) {
        return user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
}