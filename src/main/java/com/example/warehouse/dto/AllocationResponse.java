package com.example.warehouse.dto;

import com.example.warehouse.model.AllocationStatus;
import java.time.LocalDateTime;

public record AllocationResponse(
        Long allocationId,
        Long productId,
        String productName,
        Long warehouseId,
        String warehouseName,
        Integer quantity,
        AllocationStatus status,
        LocalDateTime allocatedAt,
        Integer remainingWarehouseProductStock
) {
}
