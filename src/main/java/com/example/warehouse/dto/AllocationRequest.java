package com.example.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AllocationRequest(
        @NotNull Long productId,
        @NotNull
        @Min(1) Integer quantity,
        Long warehouseId
) {
}
