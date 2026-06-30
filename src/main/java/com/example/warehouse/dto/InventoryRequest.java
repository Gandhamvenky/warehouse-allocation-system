package com.example.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InventoryRequest(
        @NotNull Long warehouseId,
        @NotNull Long productId,
        @NotNull
        @Min(0) Integer availableQuantity
) {
}
