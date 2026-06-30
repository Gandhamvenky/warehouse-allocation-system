package com.example.warehouse.dto;

import com.example.warehouse.model.WarehouseStatus;
import java.time.LocalDateTime;

public record WarehouseResponse(
        Long id,
        String name,
        String location,
        Integer capacity,
        WarehouseStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
