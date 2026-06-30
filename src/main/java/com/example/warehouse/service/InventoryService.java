package com.example.warehouse.service;

import com.example.warehouse.dto.InventoryRequest;
import com.example.warehouse.dto.InventoryResponse;
import com.example.warehouse.exception.BusinessRuleException;
import com.example.warehouse.model.Product;
import com.example.warehouse.model.Warehouse;
import com.example.warehouse.model.WarehouseInventory;
import com.example.warehouse.repository.WarehouseInventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final WarehouseInventoryRepository inventoryRepository;
    private final WarehouseService warehouseService;
    private final ProductService productService;
    private final MapperService mapperService;

    public InventoryService(
            WarehouseInventoryRepository inventoryRepository,
            WarehouseService warehouseService,
            ProductService productService,
            MapperService mapperService
    ) {
        this.inventoryRepository = inventoryRepository;
        this.warehouseService = warehouseService;
        this.productService = productService;
        this.mapperService = mapperService;
    }

    @Transactional
    public InventoryResponse upsert(InventoryRequest request) {
        Warehouse warehouse = warehouseService.getActiveWarehouse(request.warehouseId());
        Product product = productService.getProduct(request.productId());
        validateCapacity(warehouse.getId(), warehouse.getCapacity(), request.availableQuantity(), request.productId());

        WarehouseInventory inventory = inventoryRepository
                .findByWarehouseIdAndProductId(warehouse.getId(), product.getId())
                .orElseGet(WarehouseInventory::new);
        inventory.setWarehouse(warehouse);
        inventory.setProduct(product);
        inventory.setAvailableQuantity(request.availableQuantity());
        return mapperService.toInventoryResponse(inventoryRepository.save(inventory));
    }

    public void validateCapacity(Long warehouseId, int capacity, int proposedQuantityForProduct, Long productId) {
        int currentTotal = inventoryRepository.sumAvailableQuantityByWarehouseId(warehouseId);
        int existingProductQuantity = inventoryRepository.findByWarehouseIdAndProductId(warehouseId, productId)
                .map(WarehouseInventory::getAvailableQuantity)
                .orElse(0);
        int proposedTotal = currentTotal - existingProductQuantity + proposedQuantityForProduct;
        if (proposedTotal > capacity) {
            throw new BusinessRuleException("Warehouse capacity exceeded. Capacity=" + capacity + ", proposed total=" + proposedTotal);
        }
    }
}
