package com.example.warehouse.service;

import com.example.warehouse.dto.AllocationResponse;
import com.example.warehouse.dto.InventoryResponse;
import com.example.warehouse.dto.ProductResponse;
import com.example.warehouse.dto.TransferResponse;
import com.example.warehouse.dto.WarehouseResponse;
import com.example.warehouse.model.Allocation;
import com.example.warehouse.model.Product;
import com.example.warehouse.model.StockTransfer;
import com.example.warehouse.model.Warehouse;
import com.example.warehouse.model.WarehouseInventory;
import org.springframework.stereotype.Component;

@Component
public class MapperService {
    public WarehouseResponse toWarehouseResponse(Warehouse warehouse) {
        return new WarehouseResponse(
                warehouse.getId(),
                warehouse.getName(),
                warehouse.getLocation(),
                warehouse.getCapacity(),
                warehouse.getStatus(),
                warehouse.getCreatedAt(),
                warehouse.getUpdatedAt()
        );
    }

    public ProductResponse toProductResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getSku(), product.getTotalStock());
    }

    public InventoryResponse toInventoryResponse(WarehouseInventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getWarehouse().getId(),
                inventory.getWarehouse().getName(),
                inventory.getProduct().getId(),
                inventory.getProduct().getName(),
                inventory.getAvailableQuantity()
        );
    }

    public AllocationResponse toAllocationResponse(Allocation allocation, Integer remainingStock) {
        return new AllocationResponse(
                allocation.getId(),
                allocation.getProduct().getId(),
                allocation.getProduct().getName(),
                allocation.getWarehouse().getId(),
                allocation.getWarehouse().getName(),
                allocation.getQuantity(),
                allocation.getStatus(),
                allocation.getAllocatedAt(),
                remainingStock
        );
    }

    public TransferResponse toTransferResponse(StockTransfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getSourceWarehouse().getId(),
                transfer.getTargetWarehouse().getId(),
                transfer.getProduct().getId(),
                transfer.getQuantity(),
                transfer.getTransferDate()
        );
    }
}
