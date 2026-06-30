package com.example.warehouse.service;

import com.example.warehouse.dto.AllocationRequest;
import com.example.warehouse.dto.AllocationResponse;
import com.example.warehouse.exception.BusinessRuleException;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.model.Allocation;
import com.example.warehouse.model.Product;
import com.example.warehouse.model.WarehouseInventory;
import com.example.warehouse.model.WarehouseStatus;
import com.example.warehouse.repository.AllocationRepository;
import com.example.warehouse.repository.WarehouseInventoryRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AllocationService {
    private static final Logger log = LoggerFactory.getLogger(AllocationService.class);

    private final AllocationRepository allocationRepository;
    private final WarehouseInventoryRepository inventoryRepository;
    private final ProductService productService;
    private final WarehouseService warehouseService;
    private final MapperService mapperService;

    public AllocationService(
            AllocationRepository allocationRepository,
            WarehouseInventoryRepository inventoryRepository,
            ProductService productService,
            WarehouseService warehouseService,
            MapperService mapperService
    ) {
        this.allocationRepository = allocationRepository;
        this.inventoryRepository = inventoryRepository;
        this.productService = productService;
        this.warehouseService = warehouseService;
        this.mapperService = mapperService;
    }

    @Transactional
    public AllocationResponse allocate(AllocationRequest request) {
        Product product = productService.getProduct(request.productId());
        WarehouseInventory inventory = request.warehouseId() == null
                ? selectWarehouseAutomatically(product.getId(), request.quantity())
                : selectSpecificWarehouse(request.warehouseId(), product.getId());

        if (inventory.getWarehouse().getStatus() != WarehouseStatus.ACTIVE) {
            throw new BusinessRuleException("Warehouse is not active: " + inventory.getWarehouse().getId());
        }
        if (inventory.getAvailableQuantity() < request.quantity()) {
            throw new BusinessRuleException("Insufficient stock. Available=" + inventory.getAvailableQuantity());
        }

        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - request.quantity());
        inventoryRepository.save(inventory);

        Allocation allocation = new Allocation();
        allocation.setProduct(product);
        allocation.setWarehouse(inventory.getWarehouse());
        allocation.setQuantity(request.quantity());
        Allocation saved = allocationRepository.save(allocation);

        log.info(
                "AUDIT allocation confirmed allocationId={} productId={} warehouseId={} quantity={}",
                saved.getId(),
                product.getId(),
                inventory.getWarehouse().getId(),
                request.quantity()
        );

        return mapperService.toAllocationResponse(saved, inventory.getAvailableQuantity());
    }

    @Transactional(readOnly = true)
    public Page<AllocationResponse> search(Long productId, Long warehouseId, LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable) {
        return allocationRepository.search(productId, warehouseId, fromDate, toDate, pageable)
                .map(allocation -> {
                    Integer remaining = inventoryRepository
                            .findByWarehouseIdAndProductId(allocation.getWarehouse().getId(), allocation.getProduct().getId())
                            .map(WarehouseInventory::getAvailableQuantity)
                            .orElse(0);
                    return mapperService.toAllocationResponse(allocation, remaining);
                });
    }

    private WarehouseInventory selectSpecificWarehouse(Long warehouseId, Long productId) {
        warehouseService.getActiveWarehouse(warehouseId);
        return inventoryRepository.findByWarehouseIdAndProductId(warehouseId, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for warehouse " + warehouseId + " and product " + productId));
    }

    private WarehouseInventory selectWarehouseAutomatically(Long productId, Integer quantity) {
        List<WarehouseInventory> candidates = inventoryRepository
                .findCandidateInventories(productId, quantity, WarehouseStatus.ACTIVE);
        if (candidates.isEmpty()) {
            throw new BusinessRuleException("No active warehouse has enough available stock for product: " + productId);
        }
        return candidates.get(0);
    }
}
