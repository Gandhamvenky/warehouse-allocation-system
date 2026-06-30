package com.example.warehouse.dto;

public record ProductResponse(
        Long id,
        String name,
        String sku,
        Integer totalStock
) {
}
