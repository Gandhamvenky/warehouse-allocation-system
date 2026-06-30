package com.example.warehouse.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.warehouse.dto.AllocationRequest;
import com.example.warehouse.dto.AllocationResponse;
import com.example.warehouse.exception.BusinessRuleException;
import com.example.warehouse.model.Allocation;
import com.example.warehouse.model.Product;
import com.example.warehouse.model.Warehouse;
import com.example.warehouse.model.WarehouseInventory;
import com.example.warehouse.model.WarehouseStatus;
import com.example.warehouse.repository.AllocationRepository;
import com.example.warehouse.repository.WarehouseInventoryRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AllocationServiceTest {
    @Mock
    private AllocationRepository allocationRepository;
    @Mock
    private WarehouseInventoryRepository inventoryRepository;
    @Mock
    private ProductService productService;
    @Mock
    private WarehouseService warehouseService;

    private AllocationService allocationService;
    private Product product;
    private Warehouse warehouse;
    private WarehouseInventory inventory;

    @BeforeEach
    void setUp() {
        allocationService = new AllocationService(
                allocationRepository,
                inventoryRepository,
                productService,
                warehouseService,
                new MapperService()
        );
        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setSku("LAP-100");
        product.setTotalStock(100);

        warehouse = new Warehouse();
        warehouse.setId(10L);
        warehouse.setName("North");
        warehouse.setStatus(WarehouseStatus.ACTIVE);
        warehouse.setCapacity(500);

        inventory = new WarehouseInventory();
        inventory.setId(99L);
        inventory.setProduct(product);
        inventory.setWarehouse(warehouse);
        inventory.setAvailableQuantity(50);
    }

    @Test
    void allocateFromSpecificWarehouseReducesStockAndCreatesHistory() {
        when(productService.getProduct(1L)).thenReturn(product);
        when(warehouseService.getActiveWarehouse(10L)).thenReturn(warehouse);
        when(inventoryRepository.findByWarehouseIdAndProductId(10L, 1L)).thenReturn(Optional.of(inventory));
        when(allocationRepository.save(any(Allocation.class))).thenAnswer(invocation -> {
            Allocation allocation = invocation.getArgument(0);
            allocation.setId(77L);
            return allocation;
        });

        AllocationResponse response = allocationService.allocate(new AllocationRequest(1L, 20, 10L));

        assertThat(response.allocationId()).isEqualTo(77L);
        assertThat(response.remainingWarehouseProductStock()).isEqualTo(30);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(30);
        verify(inventoryRepository).save(inventory);

        ArgumentCaptor<Allocation> allocationCaptor = ArgumentCaptor.forClass(Allocation.class);
        verify(allocationRepository).save(allocationCaptor.capture());
        assertThat(allocationCaptor.getValue().getQuantity()).isEqualTo(20);
        assertThat(allocationCaptor.getValue().getProduct()).isEqualTo(product);
        assertThat(allocationCaptor.getValue().getWarehouse()).isEqualTo(warehouse);
    }

    @Test
    void automaticAllocationSelectsWarehouseWithEnoughStock() {
        when(productService.getProduct(1L)).thenReturn(product);
        when(inventoryRepository.findCandidateInventories(1L, 15, WarehouseStatus.ACTIVE)).thenReturn(List.of(inventory));
        when(allocationRepository.save(any(Allocation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AllocationResponse response = allocationService.allocate(new AllocationRequest(1L, 15, null));

        assertThat(response.warehouseId()).isEqualTo(10L);
        assertThat(response.remainingWarehouseProductStock()).isEqualTo(35);
    }

    @Test
    void allocationFailsWhenStockIsInsufficient() {
        when(productService.getProduct(1L)).thenReturn(product);
        when(warehouseService.getActiveWarehouse(10L)).thenReturn(warehouse);
        when(inventoryRepository.findByWarehouseIdAndProductId(10L, 1L)).thenReturn(Optional.of(inventory));

        assertThatThrownBy(() -> allocationService.allocate(new AllocationRequest(1L, 80, 10L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Insufficient stock");
    }
}
