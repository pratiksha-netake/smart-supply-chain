package com.smartsupply.service;

import com.smartsupply.entity.*;
import com.smartsupply.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ProcurementService {

    private final ReorderAlertRepository alertRepository;
    private final PurchaseOrderRepository poRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository movementRepository;
    private final AuditService auditService;

    public ProcurementService(
        ReorderAlertRepository alertRepository,
        PurchaseOrderRepository poRepository,
        ProductRepository productRepository,
        SupplierRepository supplierRepository,
        WarehouseRepository warehouseRepository,
        InventoryRepository inventoryRepository,
        StockMovementRepository movementRepository,
        AuditService auditService
    ) {
        this.alertRepository = alertRepository;
        this.poRepository = poRepository;
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.movementRepository = movementRepository;
        this.auditService = auditService;
    }

    public List<Map<String, Object>> listAlerts(String status) {
        List<ReorderAlert> alerts = (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status))
            ? alertRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase())
            : alertRepository.findAllByOrderByCreatedAtDesc();

        return alerts.stream().map(this::toAlertMap).toList();
    }

    @Transactional
    public Map<String, Object> updateAlertStatus(Long alertId, String newStatus) {
        ReorderAlert alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new NoSuchElementException("Alert not found: " + alertId));
        String s = newStatus.toUpperCase();
        alert.setStatus(s);
        if ("RESOLVED".equals(s) || "DISMISSED".equals(s)) {
            alert.setResolvedAt(LocalDateTime.now());
        }
        ReorderAlert saved = alertRepository.save(alert);
        auditService.log("ALERT_STATUS_UPDATED", "REORDER_ALERT", String.valueOf(alertId), "Status -> " + s);
        return toAlertMap(saved);
    }

    @Transactional
    public Map<String, Object> createPurchaseOrderFromAlert(Long alertId, Long warehouseId, Integer overrideQty, String actorEmail) {
        ReorderAlert alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new NoSuchElementException("Alert not found: " + alertId));
        Product product = alert.getProduct();
        Supplier supplier = product.getSupplier();
        Warehouse warehouse = (warehouseId != null)
            ? warehouseRepository.findById(warehouseId).orElseThrow()
            : (alert.getWarehouse() != null
                ? alert.getWarehouse()
                : warehouseRepository.findByActiveTrueOrderByNameAsc().stream().findFirst().orElseThrow());

        int qty = (overrideQty != null && overrideQty > 0) ? overrideQty : Math.max(1, alert.getRecommendedQty());

        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber("PO-" + LocalDate.now().getYear() + "-" + (1000 + poRepository.count() + 1));
        po.setSupplier(supplier);
        po.setWarehouse(warehouse);
        po.setStatus("ORDERED");
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(Math.max(1, supplier.getLeadTimeDays())));
        po.setAlertId(alert.getId());
        po.setCreatedBy(actorEmail);
        po.setApprovedBy(actorEmail);
        po.setNotes("Auto-generated from AI Reorder Alert #" + alert.getId());

        PurchaseOrderItem item = new PurchaseOrderItem();
        item.setPurchaseOrder(po);
        item.setProduct(product);
        item.setOrderedQty(qty);
        item.setReceivedQty(0);
        item.setUnitCost(product.getUnitCost());
        item.setLineTotal(product.getUnitCost().multiply(BigDecimal.valueOf(qty)));
        po.getItems().add(item);
        po.setTotalAmount(item.getLineTotal());

        PurchaseOrder savedPo = poRepository.save(po);

        alert.setStatus("ORDERED");
        alertRepository.save(alert);

        auditService.log("PO_CREATED_FROM_ALERT", "PURCHASE_ORDER", savedPo.getPoNumber(),
            String.format("Issued %s for %d x %s to %s", savedPo.getPoNumber(), qty, product.getSku(), supplier.getName()));

        return toPoMap(savedPo);
    }

    public List<Map<String, Object>> listPurchaseOrders() {
        return poRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toPoMap).toList();
    }

    @Transactional
    public Map<String, Object> createManualPurchaseOrder(Long supplierId, Long warehouseId, Long productId, int quantity, String notes, String actorEmail) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        Supplier supplier = supplierRepository.findById(supplierId).orElseThrow(() -> new NoSuchElementException("Supplier not found"));
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new NoSuchElementException("Warehouse not found"));
        Product product = productRepository.findById(productId).orElseThrow(() -> new NoSuchElementException("Product not found"));

        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber("PO-" + LocalDate.now().getYear() + "-" + (1000 + poRepository.count() + 1));
        po.setSupplier(supplier);
        po.setWarehouse(warehouse);
        po.setStatus("APPROVED");
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(Math.max(1, supplier.getLeadTimeDays())));
        po.setCreatedBy(actorEmail);
        po.setApprovedBy(actorEmail);
        po.setNotes(notes);

        PurchaseOrderItem item = new PurchaseOrderItem();
        item.setPurchaseOrder(po);
        item.setProduct(product);
        item.setOrderedQty(quantity);
        item.setReceivedQty(0);
        item.setUnitCost(product.getUnitCost());
        item.setLineTotal(product.getUnitCost().multiply(BigDecimal.valueOf(quantity)));
        po.getItems().add(item);
        po.setTotalAmount(item.getLineTotal());

        PurchaseOrder saved = poRepository.save(po);
        auditService.log("PO_CREATED", "PURCHASE_ORDER", saved.getPoNumber(),
            String.format("Created %s (%d x %s)", saved.getPoNumber(), quantity, product.getSku()));
        return toPoMap(saved);
    }

    @Transactional
    public Map<String, Object> receivePurchaseOrderGrn(Long poId, String actorEmail) {
        PurchaseOrder po = poRepository.findById(poId)
            .orElseThrow(() -> new NoSuchElementException("Purchase Order not found: " + poId));
        if ("RECEIVED".equals(po.getStatus())) {
            throw new IllegalStateException("Purchase Order already received");
        }
        if ("CANCELLED".equals(po.getStatus())) {
            throw new IllegalStateException("Cannot receive a cancelled Purchase Order");
        }

        Warehouse wh = po.getWarehouse();
        for (PurchaseOrderItem item : po.getItems()) {
            Product product = item.getProduct();
            int qty = item.getOrderedQty();
            item.setReceivedQty(qty);

            Inventory inv = inventoryRepository.findByProductIdAndWarehouseId(product.getId(), wh.getId())
                .orElseGet(() -> {
                    Inventory ni = new Inventory();
                    ni.setProduct(product);
                    ni.setWarehouse(wh);
                    ni.setAvailableQty(0);
                    return ni;
                });
            inv.setAvailableQty(inv.getAvailableQty() + qty);
            inventoryRepository.save(inv);

            StockMovement mov = new StockMovement();
            mov.setProduct(product);
            mov.setWarehouse(wh);
            mov.setMovementType("PO_RECEIPT");
            mov.setQuantityDelta(qty);
            mov.setBalanceAfter(inv.getAvailableQty());
            mov.setReferenceCode(po.getPoNumber());
            mov.setNotes("Goods Receipt Note (GRN) from " + po.getSupplier().getName());
            mov.setPerformedBy(actorEmail);
            movementRepository.save(mov);
        }

        po.setStatus("RECEIVED");
        po.setActualDeliveryDate(LocalDate.now());
        PurchaseOrder savedPo = poRepository.save(po);

        // Update supplier lead-time & reliability analytics
        Supplier sup = po.getSupplier();
        long actualLead = Math.max(1, ChronoUnit.DAYS.between(po.getCreatedAt().toLocalDate(), LocalDate.now()));
        double prevAvg = sup.getAvgActualLeadTimeDays() != null ? sup.getAvgActualLeadTimeDays() : sup.getLeadTimeDays();
        sup.setAvgActualLeadTimeDays(Math.round(((prevAvg * 0.7) + (actualLead * 0.3)) * 10.0) / 10.0);
        boolean onTime = po.getExpectedDeliveryDate() == null || !LocalDate.now().isAfter(po.getExpectedDeliveryDate());
        double prevRel = sup.getReliabilityScore() != null ? sup.getReliabilityScore() : 95.0;
        sup.setReliabilityScore(Math.round(Math.min(100.0, Math.max(50.0, prevRel * 0.85 + (onTime ? 15.0 : 8.0))) * 10.0) / 10.0);
        supplierRepository.save(sup);

        // Resolve linked reorder alert
        if (po.getAlertId() != null) {
            alertRepository.findById(po.getAlertId()).ifPresent(alert -> {
                alert.setStatus("RESOLVED");
                alert.setResolvedAt(LocalDateTime.now());
                alert.setCurrentQty(inventoryRepository.getTotalAvailableQtyByProductId(alert.getProduct().getId()));
                alertRepository.save(alert);
            });
        }

        auditService.log("PO_RECEIVED_GRN", "PURCHASE_ORDER", savedPo.getPoNumber(),
            "Goods received into " + wh.getCode() + " and stock balances updated");

        return toPoMap(savedPo);
    }

    @Transactional
    public Map<String, Object> updatePoStatus(Long poId, String status) {
        PurchaseOrder po = poRepository.findById(poId)
            .orElseThrow(() -> new NoSuchElementException("Purchase Order not found"));
        po.setStatus(status.toUpperCase());
        PurchaseOrder saved = poRepository.save(po);
        auditService.log("PO_STATUS_UPDATED", "PURCHASE_ORDER", saved.getPoNumber(), "Status -> " + saved.getStatus());
        return toPoMap(saved);
    }

    private Map<String, Object> toAlertMap(ReorderAlert a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("productId", a.getProduct().getId());
        m.put("sku", a.getProduct().getSku());
        m.put("productName", a.getProduct().getName());
        m.put("category", a.getProduct().getCategory());
        m.put("supplierId", a.getProduct().getSupplier().getId());
        m.put("supplierName", a.getProduct().getSupplier().getName());
        m.put("supplierLeadTimeDays", a.getProduct().getSupplier().getLeadTimeDays());
        m.put("currentQty", a.getCurrentQty());
        m.put("reorderLevel", a.getReorderLevel());
        m.put("dynamicRop", a.getDynamicRop());
        m.put("predictedDemand", a.getPredictedDemand());
        m.put("recommendedQty", a.getRecommendedQty());
        m.put("priority", a.getPriority());
        m.put("status", a.getStatus());
        m.put("reason", a.getReason());
        m.put("createdAt", a.getCreatedAt());
        m.put("resolvedAt", a.getResolvedAt());
        return m;
    }

    private Map<String, Object> toPoMap(PurchaseOrder po) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", po.getId());
        m.put("poNumber", po.getPoNumber());
        m.put("supplierId", po.getSupplier().getId());
        m.put("supplierName", po.getSupplier().getName());
        m.put("warehouseId", po.getWarehouse().getId());
        m.put("warehouseCode", po.getWarehouse().getCode());
        m.put("warehouseName", po.getWarehouse().getName());
        m.put("status", po.getStatus());
        m.put("totalAmount", po.getTotalAmount());
        m.put("expectedDeliveryDate", po.getExpectedDeliveryDate());
        m.put("actualDeliveryDate", po.getActualDeliveryDate());
        m.put("alertId", po.getAlertId());
        m.put("createdBy", po.getCreatedBy());
        m.put("notes", po.getNotes());
        m.put("createdAt", po.getCreatedAt());
        m.put("items", po.getItems().stream().map(i -> Map.of(
            "productId", i.getProduct().getId(),
            "sku", i.getProduct().getSku(),
            "productName", i.getProduct().getName(),
            "orderedQty", i.getOrderedQty(),
            "receivedQty", i.getReceivedQty(),
            "unitCost", i.getUnitCost(),
            "lineTotal", i.getLineTotal()
        )).toList());
        return m;
    }
}
