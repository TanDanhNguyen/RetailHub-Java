package com.retailhub.application.port.output.repository;

import com.retailhub.domain.entity.Role;

import java.util.List;
import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findById(Long id);

    Optional<Role> findByName(String name);

    List<Role> findAll();
}