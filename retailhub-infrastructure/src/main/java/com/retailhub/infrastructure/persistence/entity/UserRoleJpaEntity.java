package com.retailhub.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "user_roles", schema = "dbo")
public class UserRoleJpaEntity {

    @EmbeddedId
    private UserRoleId id;

    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_user_roles_users")
    )
    private UserJpaEntity user;

    @MapsId("roleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "role_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_user_roles_roles")
    )
    private RoleJpaEntity role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;


    protected UserRoleJpaEntity() {
    }

    public UserRoleJpaEntity(
            UserJpaEntity user,
            RoleJpaEntity role
    ) {
        this.user = user;
        this.role = role;
        this.id = new UserRoleId(
                user.getId(),
                role.getId()
        );
    }

    public UserRoleId getId() {
        return id;
    }

    public UserJpaEntity getUser() {
        return user;
    }

    public RoleJpaEntity getRole() {
        return role;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}