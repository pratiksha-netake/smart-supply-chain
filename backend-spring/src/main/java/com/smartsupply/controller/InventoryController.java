package com.smartsupply.controller;

import com.smartsupply.dto.InventoryItemDto;
import com.smartsupply.dto.StockAdjustRequest;
import com.smartsupply.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryItemDto> list(
        @RequestParam(required = false) Long warehouseId,
        @RequestParam(required = false, defaultValue = "all") String filter
    ) {
        return inventoryService.listInventory(warehouseId, filter);
    }

    @GetMapping("/paged")
    public Page<InventoryItemDto> listPaged(
        @RequestParam(required = false) Long warehouseId,
        @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return inventoryService.listInventoryPaged(warehouseId, pageable);
    }

    @PostMapping("/adjust")
    public Map<String, Object> adjust(@Valid @RequestBody StockAdjustRequest req, Authentication auth) {
        String type = req.movementType() != null ? req.movementType() : "ADJUSTMENT";
        String notes = req.notes() != null ? req.notes() : "";
        return inventoryService.adjustStock(
            req.productId(), req.warehouseId(), req.quantityDelta(), type, notes, auth.getName()
        );
    }

    @GetMapping("/movements")
    public List<Map<String, Object>> movements() {
        return inventoryService.getRecentMovements();
    }
}