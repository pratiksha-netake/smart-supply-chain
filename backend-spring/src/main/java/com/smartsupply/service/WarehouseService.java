package com.smartsupply.service;

import com.smartsupply.entity.Inventory;
import com.smartsupply.entity.Product;
import com.smartsupply.entity.StockMovement;
import com.smartsupply.entity.Warehouse;
import com.smartsupply.repository.InventoryRepository;
import com.smartsupply.repository.ProductRepository;
import com.smartsupply.repository.StockMovementRepository;
import com.smartsupply.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;
    private final AuditService auditService;

    public WarehouseService(
        WarehouseRepository warehouseRepository,
        InventoryRepository inventoryRepository,
        ProductRepository productRepository,
        StockMovementRepository movementRepository,
        AuditService auditService
    ) {
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.auditService = auditService;
    }

    public List<Map<String, Object>> listWarehousesWithStats() {
        return warehouseRepository.findAll().stream().map(w -> {
            List<Inventory> inv = inventoryRepository.findByWarehouseId(w.getId());
            int totalUnits = inv.stream().mapToInt(Inventory::getAvailableQty).sum();
            long skuCount = inv.stream().filter(i -> i.getAvailableQty() > 0).count();
            double utilization = w.getCapacityUnits() > 0
                ? Math.min(100.0, (totalUnits * 100.0) / w.getCapacityUnits())
                : 0.0;

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", w.getId());
            m.put("code", w.getCode());
            m.put("name", w.getName());
            m.put("location", w.getLocation());
            m.put("capacityUnits", w.getCapacityUnits());
            m.put("managerName", w.getManagerName());
            m.put("active", w.isActive());
            m.put("totalUnits", totalUnits);
            m.put("skuCount", skuCount);
            m.put("utilizationPct", Math.round(utilization * 10.0) / 10.0);
            return m;
        }).toList();
    }

    @Transactional
    public Warehouse saveWarehouse(Warehouse w) {
        Warehouse saved = warehouseRepository.save(w);
        auditService.log("WAREHOUSE_SAVED", "WAREHOUSE", String.valueOf(saved.getId()), "Saved warehouse " + saved.getCode());
        return saved;
    }

    @Transactional
    public Map<String, Object> transferStock(Long productId, Long fromWarehouseId, Long toWarehouseId, int quantity, String notes, String actorEmail) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Transfer quantity must be positive");
        }
        if (fromWarehouseId.equals(toWarehouseId)) {
            throw new IllegalArgumentException("Source and destination warehouses must be different");
        }

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new NoSuchElementException("Product not found"));
        Warehouse sourceWh = warehouseRepository.findById(fromWarehouseId)
            .orElseThrow(() -> new NoSuchElementException("Source warehouse not found"));
        Warehouse targetWh = warehouseRepository.findById(toWarehouseId)
            .orElseThrow(() -> new NoSuchElementException("Destination warehouse not found"));

        Inventory srcInv = inventoryRepository.findByProductIdAndWarehouseId(productId, fromWarehouseId)
            .orElseThrow(() -> new IllegalArgumentException("No inventory record at source warehouse " + sourceWh.getCode()));

        if (srcInv.getAvailableQty() < quantity) {
            throw new IllegalArgumentException("Insufficient stock at " + sourceWh.getCode() + " (available: " + srcInv.getAvailableQty() + ")");
        }

        Inventory dstInv = inventoryRepository.findByProductIdAndWarehouseId(productId, toWarehouseId)
            .orElseGet(() -> {
                Inventory ni = new Inventory();
                ni.setProduct(product);
                ni.setWarehouse(targetWh);
                ni.setAvailableQty(0);
                return ni;
            });

        srcInv.setAvailableQty(srcInv.getAvailableQty() - quantity);
        dstInv.setAvailableQty(dstInv.getAvailableQty() + quantity);
        inventoryRepository.save(srcInv);
        inventoryRepository.save(dstInv);

        String ref = "TRF-" + System.currentTimeMillis() % 1000000;

        StockMovement outMov = new StockMovement();
        outMov.setProduct(product);
        outMov.setWarehouse(sourceWh);
        outMov.setMovementType("TRANSFER_OUT");
        outMov.setQuantityDelta(-quantity);
        outMov.setBalanceAfter(srcInv.getAvailableQty());
        outMov.setReferenceCode(ref);
        outMov.setNotes("Transfer to " + targetWh.getCode() + (notes != null && !notes.isBlank() ? ": " + notes : ""));
        outMov.setPerformedBy(actorEmail);
        movementRepository.save(outMov);

        StockMovement inMov = new StockMovement();
        inMov.setProduct(product);
        inMov.setWarehouse(targetWh);
        inMov.setMovementType("TRANSFER_IN");
        inMov.setQuantityDelta(quantity);
        inMov.setBalanceAfter(dstInv.getAvailableQty());
        inMov.setReferenceCode(ref);
        inMov.setNotes("Transfer from " + sourceWh.getCode() + (notes != null && !notes.isBlank() ? ": " + notes : ""));
        inMov.setPerformedBy(actorEmail);
        movementRepository.save(inMov);

        auditService.log("STOCK_TRANSFER", "INVENTORY", ref,
            String.format("Transferred %d of %s from %s to %s", quantity, product.getSku(), sourceWh.getCode(), targetWh.getCode()));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("referenceCode", ref);
        res.put("productSku", product.getSku());
        res.put("fromWarehouse", sourceWh.getCode());
        res.put("toWarehouse", targetWh.getCode());
        res.put("quantity", quantity);
        res.put("sourceBalance", srcInv.getAvailableQty());
        res.put("destinationBalance", dstInv.getAvailableQty());
        return res;
    }
}
