package com.smartsupply.controller;

import com.smartsupply.service.SalesService;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sales")
public class SalesController {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(required = false) String q) {
        return salesService.listRecentSales(q);
    }

    @PostMapping
    public Map<String, Object> recordSale(@RequestBody Map<String, Object> body, Authentication auth) {
        Long productId = Long.valueOf(String.valueOf(body.get("productId")));
        Long warehouseId = body.get("warehouseId") != null && !String.valueOf(body.get("warehouseId")).isBlank()
            ? Long.valueOf(String.valueOf(body.get("warehouseId")))
            : null;
        int qty = Integer.parseInt(String.valueOf(body.get("quantitySold")));
        LocalDate saleDate = body.get("saleDate") != null && !String.valueOf(body.get("saleDate")).isBlank()
            ? LocalDate.parse(String.valueOf(body.get("saleDate")))
            : LocalDate.now();
        String channel = body.get("channel") != null ? String.valueOf(body.get("channel")) : "STORE";
        return salesService.recordSale(productId, warehouseId, qty, saleDate, channel, auth.getName());
    }

    @PostMapping(value = "/import-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> importCsv(@RequestPart("file") MultipartFile file, Authentication auth) {
        return salesService.importHistoricalSalesCsv(file, auth.getName());
    }
}
