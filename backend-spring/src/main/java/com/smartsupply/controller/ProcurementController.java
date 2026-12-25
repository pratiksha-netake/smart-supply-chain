package com.smartsupply.controller;

import com.smartsupply.service.ProcurementService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ProcurementController {

    private final ProcurementService procurementService;

    public ProcurementController(ProcurementService procurementService) {
        this.procurementService = procurementService;
    }

    @GetMapping("/alerts")
    public List<Map<String, Object>> listAlerts(@RequestParam(required = false, defaultValue = "ALL") String status) {
        return procurementService.listAlerts(status);
    }

    @PutMapping("/alerts/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> updateAlertStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return procurementService.updateAlertStatus(id, body.getOrDefault("status", "APPROVED"));
    }

    @PostMapping("/alerts/{id}/create-po")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> createPoFromAlert(
        @PathVariable Long id,
        @RequestBody(required = false) Map<String, Object> body,
        Authentication auth
    ) {
        Long whId = (body != null && body.get("warehouseId") != null)
            ? Long.valueOf(String.valueOf(body.get("warehouseId")))
            : null;
        Integer qty = (body != null && body.get("quantity") != null)
            ? Integer.valueOf(String.valueOf(body.get("quantity")))
            : null;
        return procurementService.createPurchaseOrderFromAlert(id, whId, qty, auth.getName());
    }

    @GetMapping("/purchase-orders")
    public List<Map<String, Object>> listPos() {
        return procurementService.listPurchaseOrders();
    }

    @PostMapping("/purchase-orders")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> createPo(@RequestBody Map<String, Object> body, Authentication auth) {
        Long supplierId = Long.valueOf(String.valueOf(body.get("supplierId")));
        Long warehouseId = Long.valueOf(String.valueOf(body.get("warehouseId")));
        Long productId = Long.valueOf(String.valueOf(body.get("productId")));
        int qty = Integer.parseInt(String.valueOf(body.get("quantity")));
        String notes = body.get("notes") != null ? String.valueOf(body.get("notes")) : "";
        return procurementService.createManualPurchaseOrder(supplierId, warehouseId, productId, qty, notes, auth.getName());
    }

    @PutMapping("/purchase-orders/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> updatePoStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return procurementService.updatePoStatus(id, body.get("status"));
    }

    @PostMapping("/purchase-orders/{id}/receive")
    public Map<String, Object> receiveGrn(@PathVariable Long id, Authentication auth) {
        return procurementService.receivePurchaseOrderGrn(id, auth.getName());
    }
}
