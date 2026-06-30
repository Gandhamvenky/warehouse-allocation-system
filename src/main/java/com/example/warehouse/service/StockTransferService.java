package com.example.warehouse.service;

import com.example.warehouse.dto.TransferRequest;
import com.example.warehouse.dto.TransferResponse;
import com.example.warehouse.exception.BusinessRuleException;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.model.Product;
import com.example.warehouse.model.StockTransfer;
import com.example.warehouse.model.Warehouse;
import com.example.warehouse.model.WarehouseInventory;
import com.example.warehouse.repository.StockTransferRepository;
import com.example.warehouse.repository.WarehouseInventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockTransferService {
    private static final Logger log = LoggerFactory.getLogger(StockTransferService.class);

    private final StockTransferRepository transferRepository;
    private final WarehouseInventoryRepository inventoryRepository;
    private final WarehouseService warehouseService;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final MapperService mapperService;

    public StockTransferService(
            StockTransferRepository transferRepository,
            WarehouseInventoryRepository inventoryRepository,
            WarehouseService warehouseService,
            ProductService productService,
            InventoryService inventoryService,
            MapperService mapperService
    ) {
        this.transferRepository = transferRepository;
        this.inventoryRepository = inventoryRepository;
        this.warehouseService = warehouseService;
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.mapperService = mapperService;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        if (request.sourceWarehouseId().equals(request.targetWarehouseId())) {
            throw new BusinessRuleException("Source and target warehouse must be different");
        }

        Warehouse source = warehouseService.getActiveWarehouse(request.sourceWarehouseId());
        Warehouse target = warehouseService.getActiveWarehouse(request.targetWarehouseId());
        Product product = productService.getProduct(request.productId());

        WarehouseInventory sourceInventory = inventoryRepository
                .findByWarehouseIdAndProductId(source.getId(), product.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Source inventory not found"));
        if (sourceInventory.getAvailableQuantity() < request.quantity()) {
            throw new BusinessRuleException("Insufficient stock in source warehouse");
        }

        WarehouseInventory targetInventory = inventoryRepository
                .findByWarehouseIdAndProductId(target.getId(), product.getId())
                .orElseGet(WarehouseInventory::new);
        int targetCurrent = targetInventory.getAvailableQuantity() == null ? 0 : targetInventory.getAvailableQuantity();
        inventoryService.validateCapacity(target.getId(), target.getCapacity(), targetCurrent + request.quantity(), product.getId());

        sourceInventory.setAvailableQuantity(sourceInventory.getAvailableQuantity() - request.quantity());
        targetInventory.setWarehouse(target);
        targetInventory.setProduct(product);
        targetInventory.setAvailableQuantity(targetCurrent + request.quantity());

        inventoryRepository.save(sourceInventory);
        inventoryRepository.save(targetInventory);

        StockTransfer transfer = new StockTransfer();
        transfer.setSourceWarehouse(source);
        transfer.setTargetWarehouse(target);
        transfer.setProduct(product);
        transfer.setQuantity(request.quantity());
        StockTransfer saved = transferRepository.save(transfer);

        log.info(
                "AUDIT stock transfer transferId={} productId={} sourceWarehouseId={} targetWarehouseId={} quantity={}",
                saved.getId(),
                product.getId(),
                source.getId(),
                target.getId(),
                request.quantity()
        );

        return mapperService.toTransferResponse(saved);
    }
}
