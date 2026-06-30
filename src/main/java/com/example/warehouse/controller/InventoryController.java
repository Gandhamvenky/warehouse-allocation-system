package com.example.warehouse.controller;

import com.example.warehouse.dto.InventoryRequest;
import com.example.warehouse.dto.InventoryResponse;
import com.example.warehouse.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public InventoryResponse upsert(@Valid @RequestBody InventoryRequest request) {
        return inventoryService.upsert(request);
    }
}
