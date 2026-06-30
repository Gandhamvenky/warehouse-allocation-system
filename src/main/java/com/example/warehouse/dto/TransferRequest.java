package com.example.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TransferRequest(
        @NotNull Long sourceWarehouseId,
        @NotNull Long targetWarehouseId,
        @NotNull Long productId,
        @NotNull
        @Min(1) Integer quantity
) {
}
