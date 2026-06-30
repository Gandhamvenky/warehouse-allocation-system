package com.example.warehouse.service;

import com.example.warehouse.dto.WarehouseRequest;
import com.example.warehouse.dto.WarehouseResponse;
import com.example.warehouse.exception.BusinessRuleException;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.model.Warehouse;
import com.example.warehouse.model.WarehouseStatus;
import com.example.warehouse.repository.WarehouseInventoryRepository;
import com.example.warehouse.repository.WarehouseRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    private final WarehouseInventoryRepository inventoryRepository;
    private final MapperService mapperService;

    public WarehouseService(
            WarehouseRepository warehouseRepository,
            WarehouseInventoryRepository inventoryRepository,
            MapperService mapperService
    ) {
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.mapperService = mapperService;
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> findAllVisible() {
        return warehouseRepository.findByStatusNot(WarehouseStatus.DELETED)
                .stream()
                .map(mapperService::toWarehouseResponse)
                .toList();
    }

    @Transactional
    public WarehouseResponse create(WarehouseRequest request) {
        Warehouse warehouse = new Warehouse();
        warehouse.setName(request.name());
        warehouse.setLocation(request.location());
        warehouse.setCapacity(request.capacity());
        warehouse.setStatus(WarehouseStatus.ACTIVE);
        return mapperService.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse update(Long id, WarehouseRequest request) {
        Warehouse warehouse = getVisibleWarehouse(id);
        int currentStock = inventoryRepository.sumAvailableQuantityByWarehouseId(id);
        if (request.capacity() < currentStock) {
            throw new BusinessRuleException("Warehouse capacity cannot be less than current stock: " + currentStock);
        }
        warehouse.setName(request.name());
        warehouse.setLocation(request.location());
        warehouse.setCapacity(request.capacity());
        warehouse.setUpdatedAt(LocalDateTime.now());
        return mapperService.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse activate(Long id) {
        Warehouse warehouse = getVisibleWarehouse(id);
        warehouse.setStatus(WarehouseStatus.ACTIVE);
        warehouse.setUpdatedAt(LocalDateTime.now());
        return mapperService.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse deactivate(Long id) {
        Warehouse warehouse = getVisibleWarehouse(id);
        warehouse.setStatus(WarehouseStatus.INACTIVE);
        warehouse.setUpdatedAt(LocalDateTime.now());
        return mapperService.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    @Transactional
    public void softDelete(Long id) {
        Warehouse warehouse = getVisibleWarehouse(id);
        warehouse.setStatus(WarehouseStatus.DELETED);
        warehouse.setDeletedAt(LocalDateTime.now());
        warehouse.setUpdatedAt(LocalDateTime.now());
        warehouseRepository.save(warehouse);
    }

    public Warehouse getActiveWarehouse(Long id) {
        Warehouse warehouse = getVisibleWarehouse(id);
        if (warehouse.getStatus() != WarehouseStatus.ACTIVE) {
            throw new BusinessRuleException("Warehouse is not active: " + id);
        }
        return warehouse;
    }

    public Warehouse getVisibleWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + id));
        if (warehouse.getStatus() == WarehouseStatus.DELETED) {
            throw new ResourceNotFoundException("Warehouse not found: " + id);
        }
        return warehouse;
    }
}
