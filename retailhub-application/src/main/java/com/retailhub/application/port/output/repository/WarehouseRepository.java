package com.retailhub.application.port.output.repository;

import com.retailhub.domain.entity.Warehouse;

import java.util.Optional;

public interface WarehouseRepository {

    Warehouse save(Warehouse warehouse);

    Optional<Warehouse> findById(Long id);

    Optional<Warehouse> findByCode(String code);

    boolean existsByCode(String code);
}