package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.Role;
import com.retailhub.infrastructure.persistence.entity.RoleJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public Role toDomain(RoleJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Role.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getDescription()
        );
    }

    public RoleJpaEntity toEntity(Role domain) {
        if (domain == null) {
            return null;
        }

        RoleJpaEntity entity = new RoleJpaEntity();

        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());

        return entity;
    }

    public void updateEntity(
            Role domain,
            RoleJpaEntity entity
    ) {
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
    }
}