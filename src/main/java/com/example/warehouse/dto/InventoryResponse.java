package com.example.warehouse.dto;

public record InventoryResponse(
        Long id,
        Long warehouseId,
        String warehouseName,
        Long productId,
        String productName,
        Integer availableQuantity
) {
}
