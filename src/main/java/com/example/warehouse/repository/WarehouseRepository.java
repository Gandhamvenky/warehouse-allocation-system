package com.example.warehouse.repository;

import com.example.warehouse.model.Warehouse;
import com.example.warehouse.model.WarehouseStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    List<Warehouse> findByStatusNot(WarehouseStatus status);
}
