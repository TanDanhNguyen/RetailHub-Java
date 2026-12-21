package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.domain.entity.Role;
import com.retailhub.infrastructure.persistence.entity.RoleJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.RoleMapper;
import com.retailhub.infrastructure.persistence.repository.RoleJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleRepositoryAdapterTest {

    @Mock
    private RoleJpaRepository roleJpaRepository;

    @Mock
    private RoleMapper roleMapper;

    private RoleRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new RoleRepositoryAdapter(
                roleJpaRepository,
                roleMapper
        );
    }

    @Test
    void shouldFindRoleById() {
        RoleJpaEntity entity = mock(RoleJpaEntity.class);
        Role expected = Role.reconstitute(
                1L,
                "ADMIN",
                "System administrator"
        );

        when(roleJpaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(roleMapper.toDomain(entity))
                .thenReturn(expected);

        Optional<Role> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(expected.getName(), result.get().getName());
    }

    @Test
    void shouldFindRoleByName() {
        RoleJpaEntity entity = mock(RoleJpaEntity.class);
        Role expected = Role.reconstitute(
                2L,
                "STAFF",
                "Store staff"
        );

        when(roleJpaRepository.findByName("STAFF"))
                .thenReturn(Optional.of(entity));

        when(roleMapper.toDomain(entity))
                .thenReturn(expected);

        Optional<Role> result = adapter.findByName("STAFF");

        assertTrue(result.isPresent());
        assertEquals("STAFF", result.get().getName());
    }

    @Test
    void shouldReturnAllRoles() {
        RoleJpaEntity admin = mock(RoleJpaEntity.class);
        RoleJpaEntity staff = mock(RoleJpaEntity.class);

        when(roleJpaRepository.findAll())
                .thenReturn(List.of(admin, staff));

        when(roleMapper.toDomain(admin))
                .thenReturn(Role.reconstitute(
                        1L, "ADMIN", "Administrator"
                ));

        when(roleMapper.toDomain(staff))
                .thenReturn(Role.reconstitute(
                        2L, "STAFF", "Staff"
                ));

        List<Role> result = adapter.findAll();

        assertEquals(2, result.size());
        assertEquals("ADMIN", result.get(0).getName());
        assertEquals("STAFF", result.get(1).getName());
    }
}