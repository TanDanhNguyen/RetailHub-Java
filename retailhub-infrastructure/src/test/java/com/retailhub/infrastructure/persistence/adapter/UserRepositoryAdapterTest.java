package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.domain.entity.User;
import com.retailhub.infrastructure.persistence.entity.UserJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.UserMapper;
import com.retailhub.infrastructure.persistence.repository.RoleJpaRepository;
import com.retailhub.infrastructure.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    @Mock
    private UserJpaRepository userJpaRepository;

    @Mock
    private RoleJpaRepository roleJpaRepository;

    @Mock
    private UserMapper userMapper;

    private UserRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new UserRepositoryAdapter(
                userJpaRepository,
                roleJpaRepository,
                userMapper
        );
    }

    @Test
    void shouldFindUserById() {
        UserJpaEntity entity = mock(UserJpaEntity.class);
        User expected = createUser();

        when(userJpaRepository.findById(1L))
                .thenReturn(Optional.of(entity));

        when(userMapper.toDomain(entity))
                .thenReturn(expected);

        Optional<User> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());

        verify(userJpaRepository).findById(1L);
        verify(userMapper).toDomain(entity);
    }

    @Test
    void shouldFindUserByUsername() {
        UserJpaEntity entity = mock(UserJpaEntity.class);
        User expected = createUser();

        when(userJpaRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(entity));

        when(userMapper.toDomain(entity))
                .thenReturn(expected);

        Optional<User> result = adapter.findByUsername("testuser");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    void shouldFindUserByEmail() {
        UserJpaEntity entity = mock(UserJpaEntity.class);
        User expected = createUser();

        when(userJpaRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(entity));

        when(userMapper.toDomain(entity))
                .thenReturn(expected);

        Optional<User> result = adapter.findByEmail("test@example.com");

        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    void shouldCheckUsernameExists() {
        when(userJpaRepository.existsByUsername("testuser"))
                .thenReturn(true);

        assertTrue(adapter.existsByUsername("testuser"));
    }

    @Test
    void shouldCheckEmailExists() {
        when(userJpaRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertTrue(adapter.existsByEmail("test@example.com"));
    }

    @Test
    void shouldReturnEmptyWhenUserNotFound() {
        when(userJpaRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(adapter.findById(99L).isEmpty());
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