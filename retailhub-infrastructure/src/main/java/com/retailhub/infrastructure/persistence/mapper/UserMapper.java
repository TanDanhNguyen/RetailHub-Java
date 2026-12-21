package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Role;
import com.retailhub.domain.entity.User;
import com.retailhub.infrastructure.persistence.entity.RoleJpaEntity;
import com.retailhub.infrastructure.persistence.entity.UserJpaEntity;
import com.retailhub.infrastructure.persistence.entity.UserRoleJpaEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    private final RoleMapper roleMapper;

    public UserMapper(RoleMapper roleMapper) {
        this.roleMapper = roleMapper;
    }

    public User toDomain(UserJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        Set<Role> roles = entity.getUserRoles()
                .stream()
                .map(UserRoleJpaEntity::getRole)
                .map(roleMapper::toDomain)
                .collect(Collectors.toSet());

        return User.reconstitute(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getFullName(),
                entity.isActive(),
                roles
        );
    }

    public UserJpaEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }

        UserJpaEntity entity = new UserJpaEntity();

        entity.setUsername(domain.getUsername());
        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setFullName(domain.getFullName());
        entity.setActive(domain.isActive());

        return entity;
    }

    public void updateEntity(
            User domain,
            UserJpaEntity entity
    ) {
        entity.setUsername(domain.getUsername());
        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setFullName(domain.getFullName());
        entity.setActive(domain.isActive());
    }
}