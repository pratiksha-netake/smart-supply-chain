package com.smartsupply.service;

import com.smartsupply.dto.InventoryItemDto;
import com.smartsupply.entity.*;
import com.smartsupply.repository.*;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockMovementRepository movementRepository;
    private final ReorderAlertRepository alertRepository;
    private final DemandForecastRepository forecastRepository;
    private final AuditService auditService;
    private final AlertStreamService alertStreamService;

    public InventoryService(
        InventoryRepository inventoryRepository,
        ProductRepository productRepository,
        WarehouseRepository warehouseRepository,
        StockMovementRepository movementRepository,
        ReorderAlertRepository alertRepository,
        DemandForecastRepository forecastRepository,
        AuditService auditService,
        AlertStreamService alertStreamService
    ) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.movementRepository = movementRepository;
        this.alertRepository = alertRepository;
        this.forecastRepository = forecastRepository;
        this.auditService = auditService;
        this.alertStreamService = alertStreamService;
    }

    @Transactional(readOnly = true)
    public List<InventoryItemDto> listInventory(Long warehouseId, String filter) {
        List<Inventory> rows = (warehouseId != null)
            ? inventoryRepository.findByWarehouseId(warehouseId)
            : inventoryRepository.findAll();

        Map<Long, Integer> totalQtyByProduct = loadTotalQtyMap();
        Map<Long, Integer> dynamicRopByProduct = loadLatestRopMap();

        List<InventoryItemDto> out = new ArrayList<>();
        for (Inventory inv : rows) {
            InventoryItemDto dto = toInventoryItemDto(inv, totalQtyByProduct, dynamicRopByProduct);
            if ("low".equalsIgnoreCase(filter) && !dto.lowStock()) continue;
            if ("healthy".equalsIgnoreCase(filter) && dto.lowStock()) continue;
            out.add(dto);
        }
        out.sort(Comparator.comparing((InventoryItemDto d) -> !d.lowStock())
            .thenComparing(InventoryItemDto::sku));
        return out;
    }

    @Transactional(readOnly = true)
    public Page<InventoryItemDto> listInventoryPaged(Long warehouseId, Pageable pageable) {
        Page<Inventory> page = (warehouseId != null)
            ? inventoryRepository.findByWarehouseId(warehouseId, pageable)
            : inventoryRepository.findAll(pageable);

        Map<Long, Integer> totalQtyByProduct = loadTotalQtyMap();
        Map<Long, Integer> dynamicRopByProduct = loadLatestRopMap();

        return page.map(inv -> toInventoryItemDto(inv, totalQtyByProduct, dynamicRopByProduct));
    }

    private Map<Long, Integer> loadTotalQtyMap() {
        Map<Long, Integer> map = new HashMap<>();
        for (Object[] row : inventoryRepository.getTotalAvailableQtyGroupedByProduct()) {
            map.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
        }
        return map;
    }

    private Map<Long, Integer> loadLatestRopMap() {
        Map<Long, Integer> map = new HashMap<>();
        for (Object[] row : forecastRepository.findLatestDynamicRopByProduct()) {
            if (row[1] != null) {
                map.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
            }
        }
        return map;
    }

    private InventoryItemDto toInventoryItemDto(
        Inventory inv, Map<Long, Integer> totalQtyByProduct, Map<Long, Integer> dynamicRopByProduct
    ) {
        Product p = inv.getProduct();
        int totalQty = totalQtyByProduct.getOrDefault(p.getId(), inv.getAvailableQty());
        int dynamicRop = dynamicRopByProduct.getOrDefault(p.getId(), p.getReorderLevel());
        boolean isLow = totalQty <= dynamicRop;

        return new InventoryItemDto(
            inv.getId(),
            p.getId(),
            p.getSku(),
            p.getName(),
            p.getCategory(),
            inv.getWarehouse().getId(),
            inv.getWarehouse().getCode(),
            inv.getWarehouse().getName(),
            inv.getAvailableQty(),
            totalQty,
            p.getReorderLevel(),
            dynamicRop,
            totalQty - dynamicRop,
            isLow,
            p.getAbcClass() + p.getXyzClass(),
            inv.getLastUpdated()
        );
    }

    @CacheEvict(value = {"dashboardSummary", "productsEnriched"}, allEntries = true)
    @Transactional
    public Map<String, Object> adjustStock(Long productId, Long warehouseId, int quantityDelta, String movementType, String notes, String actorEmail) {
        if (quantityDelta == 0) throw new IllegalArgumentException("Quantity delta cannot be zero");
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new NoSuchElementException("Product not found"));
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
            .orElseThrow(() -> new NoSuchElementException("Warehouse not found"));

        Inventory inv = inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId)
            .orElseGet(() -> {
                Inventory ni = new Inventory();
                ni.setProduct(product);
                ni.setWarehouse(warehouse);
                ni.setAvailableQty(0);
                return ni;
            });

        int nextBalance = inv.getAvailableQty() + quantityDelta;
        if (nextBalance < 0) {
            throw new IllegalArgumentException("Insufficient stock at " + warehouse.getCode() + ". Available: " + inv.getAvailableQty());
        }
        inv.setAvailableQty(nextBalance);
        inventoryRepository.save(inv);

        String type = (movementType != null && !movementType.isBlank())
            ? movementType.toUpperCase()
            : (quantityDelta > 0 ? "RESTOCK" : "ADJUSTMENT");

        String ref = "ADJ-" + System.currentTimeMillis() % 1000000;
        StockMovement mov = new StockMovement();
        mov.setProduct(product);
        mov.setWarehouse(warehouse);
        mov.setMovementType(type);
        mov.setQuantityDelta(quantityDelta);
        mov.setBalanceAfter(nextBalance);
        mov.setReferenceCode(ref);
        mov.setNotes(notes != null ? notes : "Manual stock adjustment");
        mov.setPerformedBy(actorEmail);
        movementRepository.save(mov);

        evaluateAndTriggerReorderAlert(product, warehouse);

        auditService.log("STOCK_ADJUSTED", "INVENTORY", ref,
            String.format("%s %+d units of %s at %s (balance=%d)", type, quantityDelta, product.getSku(), warehouse.getCode(), nextBalance));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("productId", product.getId());
        res.put("sku", product.getSku());
        res.put("warehouseCode", warehouse.getCode());
        res.put("quantityDelta", quantityDelta);
        res.put("newBalance", nextBalance);
        res.put("referenceCode", ref);

        alertStreamService.publishEvent("STOCK_ADJUSTED", res);
        return res;
    }

    @Transactional
    public void evaluateAndTriggerReorderAlert(Product product, Warehouse warehouse) {
        int totalQty = inventoryRepository.getTotalAvailableQtyByProductId(product.getId());
        Optional<DemandForecast> latestFc = forecastRepository.findTopByProductIdOrderByGeneratedAtDesc(product.getId());

        int dynamicRop = latestFc.map(DemandForecast::getDynamicRop).filter(Objects::nonNull).orElse(product.getReorderLevel());
        double predictedDaily = latestFc.map(DemandForecast::getPredictedDailyDemand).orElse(
            Math.max(1.0, product.getReorderLevel() / (double) Math.max(1, product.getSupplier().getLeadTimeDays()))
        );
        int lead = Math.max(1, product.getSupplier().getLeadTimeDays());
        int review = Math.max(1, product.getReviewPeriodDays());
        int safety = latestFc.map(DemandForecast::getComputedSafetyStock).filter(Objects::nonNull).orElse(product.getSafetyStock());
        int recQty = Math.max(10, (int) Math.ceil(predictedDaily * (lead + review) + safety - totalQty));

        Optional<ReorderAlert> openAlert = alertRepository.findTopByProductIdAndStatusInOrderByCreatedAtDesc(
            product.getId(), List.of("PENDING", "APPROVED", "ORDERED")
        );

        if (totalQty <= dynamicRop) {
            ReorderAlert alert = openAlert.orElseGet(ReorderAlert::new);
            alert.setProduct(product);
            alert.setWarehouse(warehouse);
            alert.setCurrentQty(totalQty);
            alert.setReorderLevel(product.getReorderLevel());
            alert.setDynamicRop(dynamicRop);
            alert.setPredictedDemand(Math.round(predictedDaily * 30.0 * 10.0) / 10.0);
            alert.setRecommendedQty(recQty);
            alert.setPriority(totalQty == 0 || totalQty < dynamicRop * 0.4 ? "CRITICAL" : "HIGH");
            if (alert.getStatus() == null || "RESOLVED".equals(alert.getStatus())) {
                alert.setStatus("PENDING");
            }
            alert.setReason(String.format(
                "Total stock (%d) <= Dynamic ROP (%d). Predicted velocity: %.1f/day (Lead: %dd). Recommended order: %d units.",
                totalQty, dynamicRop, predictedDaily, lead, recQty
            ));
            alertRepository.save(alert);

            Map<String, Object> alertEvent = new LinkedHashMap<>();
            alertEvent.put("sku", product.getSku());
            alertEvent.put("productName", product.getName());
            alertEvent.put("warehouseCode", warehouse.getCode());
            alertEvent.put("currentQty", totalQty);
            alertEvent.put("dynamicRop", dynamicRop);
            alertEvent.put("recommendedQty", recQty);
            alertEvent.put("priority", alert.getPriority());
            alertEvent.put("reason", alert.getReason());
            alertStreamService.publishEvent("LOW_STOCK_ALERT", alertEvent);
        } else if (openAlert.isPresent() && "PENDING".equals(openAlert.get().getStatus())) {
            ReorderAlert alert = openAlert.get();
            alert.setStatus("RESOLVED");
            alert.setResolvedAt(LocalDateTime.now());
            alert.setCurrentQty(totalQty);
            alertRepository.save(alert);

            alertStreamService.publishEvent("ALERT_RESOLVED", Map.of(
                "sku", product.getSku(),
                "productName", product.getName(),
                "currentQty", totalQty
            ));
        }
    }

    public List<Map<String, Object>> getRecentMovements() {
        return movementRepository.findTop100ByOrderByCreatedAtDesc().stream().map(m -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", m.getId());
            row.put("sku", m.getProduct().getSku());
            row.put("productName", m.getProduct().getName());
            row.put("warehouseCode", m.getWarehouse().getCode());
            row.put("movementType", m.getMovementType());
            row.put("quantityDelta", m.getQuantityDelta());
            row.put("balanceAfter", m.getBalanceAfter());
            row.put("referenceCode", m.getReferenceCode());
            row.put("notes", m.getNotes());
            row.put("performedBy", m.getPerformedBy());
            row.put("createdAt", m.getCreatedAt());
            return row;
        }).toList();
    }
}