package com.example.warehouse.dto;

import java.time.LocalDateTime;

public record TransferResponse(
        Long transferId,
        Long sourceWarehouseId,
        Long targetWarehouseId,
        Long productId,
        Integer quantity,
        LocalDateTime transferDate
) {
}
