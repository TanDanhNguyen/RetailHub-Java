package com.retailhub.infrastructure.persistence.adapter;

import com.retailhub.application.port.output.repository.UserRepository;
import com.retailhub.domain.entity.Role;
import com.retailhub.domain.entity.User;
import com.retailhub.infrastructure.persistence.entity.RoleJpaEntity;
import com.retailhub.infrastructure.persistence.entity.UserJpaEntity;
import com.retailhub.infrastructure.persistence.entity.UserRoleJpaEntity;
import com.retailhub.infrastructure.persistence.mapper.UserMapper;
import com.retailhub.infrastructure.persistence.repository.RoleJpaRepository;
import com.retailhub.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserMapper mapper;
    private final RoleJpaRepository roleJpaRepository;

    public UserRepositoryAdapter(
            UserJpaRepository jpaRepository,
            RoleJpaRepository roleJpaRepository,
            UserMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.roleJpaRepository = roleJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaRepository.findByUsername(username)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public User save(User user) {
        UserJpaEntity entity = user.isPersisted()
                ? jpaRepository.findById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + user.getId()
                ))
                : mapper.toEntity(user);

        mapper.updateEntity(user, entity);

        UserJpaEntity saved = jpaRepository.save(entity);

        synchronizeRoles(user, saved);

        UserJpaEntity result = jpaRepository.save(saved);

        return mapper.toDomain(result);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private void synchronizeRoles(
            User user,
            UserJpaEntity userEntity
    ) {
        var requestedRoleIds = user.getRoles()
                .stream()
                .map(Role::getId)
                .collect(java.util.stream.Collectors.toSet());

        userEntity.getUserRoles().removeIf(
                userRole -> !requestedRoleIds.contains(
                        userRole.getRole().getId()
                )
        );

        var existingRoleIds = userEntity.getUserRoles()
                .stream()
                .map(userRole -> userRole.getRole().getId())
                .collect(java.util.stream.Collectors.toSet());

        for (Role domainRole : user.getRoles()) {
            if (existingRoleIds.contains(domainRole.getId())) {
                continue;
            }

            RoleJpaEntity roleEntity = roleJpaRepository
                    .findById(domainRole.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Role not found: " + domainRole.getId()
                    ));

            userEntity.getUserRoles().add(
                    new UserRoleJpaEntity(userEntity, roleEntity)
            );
        }
    }
}