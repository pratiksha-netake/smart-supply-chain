package com.smartsupply.controller;

import com.smartsupply.entity.Warehouse;
import com.smartsupply.service.WarehouseService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return warehouseService.listWarehousesWithStats();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Warehouse create(@RequestBody Warehouse warehouse) {
        return warehouseService.saveWarehouse(warehouse);
    }

    @PostMapping("/transfer")
    public Map<String, Object> transfer(@RequestBody Map<String, Object> body, Authentication auth) {
        Long productId = Long.valueOf(String.valueOf(body.get("productId")));
        Long fromWh = Long.valueOf(String.valueOf(body.get("fromWarehouseId")));
        Long toWh = Long.valueOf(String.valueOf(body.get("toWarehouseId")));
        int qty = Integer.parseInt(String.valueOf(body.get("quantity")));
        String notes = body.get("notes") != null ? String.valueOf(body.get("notes")) : "";
        return warehouseService.transferStock(productId, fromWh, toWh, qty, notes, auth.getName());
    }
}
