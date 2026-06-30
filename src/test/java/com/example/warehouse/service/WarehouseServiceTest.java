package com.example.warehouse.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.warehouse.dto.WarehouseRequest;
import com.example.warehouse.exception.BusinessRuleException;
import com.example.warehouse.model.Warehouse;
import com.example.warehouse.model.WarehouseStatus;
import com.example.warehouse.repository.WarehouseInventoryRepository;
import com.example.warehouse.repository.WarehouseRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {
    @Mock
    private WarehouseRepository warehouseRepository;
    @Mock
    private WarehouseInventoryRepository inventoryRepository;

    private WarehouseService warehouseService;

    @BeforeEach
    void setUp() {
        warehouseService = new WarehouseService(warehouseRepository, inventoryRepository, new MapperService());
    }

    @Test
    void updateRejectsCapacityLowerThanCurrentStock() {
        Warehouse warehouse = new Warehouse();
        warehouse.setId(1L);
        warehouse.setName("North");
        warehouse.setLocation("Delhi");
        warehouse.setCapacity(100);
        warehouse.setStatus(WarehouseStatus.ACTIVE);

        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
        when(inventoryRepository.sumAvailableQuantityByWarehouseId(1L)).thenReturn(75);

        assertThatThrownBy(() -> warehouseService.update(1L, new WarehouseRequest("North", "Delhi", 50)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("current stock");
    }
}
