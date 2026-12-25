package com.smartsupply.service;

import com.smartsupply.entity.*;
import com.smartsupply.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ProductService {

    private record ForecastSummary(Integer dynamicRop, Double predictedDailyDemand, String modelUsed) {}

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockMovementRepository movementRepository;
    private final DemandForecastRepository forecastRepository;
    private final AuditService auditService;

    public ProductService(
        ProductRepository productRepository,
        SupplierRepository supplierRepository,
        InventoryRepository inventoryRepository,
        WarehouseRepository warehouseRepository,
        StockMovementRepository movementRepository,
        DemandForecastRepository forecastRepository,
        AuditService auditService
    ) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.inventoryRepository = inventoryRepository;
        this.warehouseRepository = warehouseRepository;
        this.movementRepository = movementRepository;
        this.forecastRepository = forecastRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listAllEnriched() {
        List<Product> products = productRepository.findAllByOrderByNameAsc();

        Map<Long, List<Inventory>> invByProduct = new HashMap<>();
        for (Inventory inv : inventoryRepository.findAll()) {
            invByProduct.computeIfAbsent(inv.getProduct().getId(), k -> new ArrayList<>()).add(inv);
        }

        Map<Long, ForecastSummary> forecastByProduct = new HashMap<>();
        for (Object[] row : forecastRepository.findLatestForecastSummaryByProduct()) {
            Long productId = ((Number) row[0]).longValue();
            Integer dynamicRop = row[1] != null ? ((Number) row[1]).intValue() : null;
            Double predictedDaily = row[2] != null ? ((Number) row[2]).doubleValue() : null;
            String modelUsed = row[3] != null ? String.valueOf(row[3]) : null;
            forecastByProduct.put(productId, new ForecastSummary(dynamicRop, predictedDaily, modelUsed));
        }

        return products.stream()
            .map(p -> buildEnrichedMap(
                p,
                invByProduct.getOrDefault(p.getId(), List.of()),
                forecastByProduct.get(p.getId())
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getById(Long id) {
        Product p = productRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        return toEnrichedMap(p);
    }

    @Transactional
    public Map<String, Object> createProduct(Map<String, Object> body, String actorEmail) {
        String sku = String.valueOf(body.getOrDefault("sku", "")).trim().toUpperCase();
        if (sku.isBlank()) throw new IllegalArgumentException("SKU is required");
        if (productRepository.findBySkuIgnoreCase(sku).isPresent()) {
            throw new IllegalStateException("Product with SKU already exists: " + sku);
        }

        Long supplierId = Long.valueOf(String.valueOf(body.get("supplierId")));
        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new NoSuchElementException("Supplier not found: " + supplierId));

        Product p = new Product();
        p.setSku(sku);
        p.setName(String.valueOf(body.get("name")).trim());
        p.setCategory(String.valueOf(body.getOrDefault("category", "General")).trim());
        p.setDescription(body.get("description") != null ? String.valueOf(body.get("description")) : "");
        BigDecimal unitPrice = new BigDecimal(String.valueOf(body.get("unitPrice")));
        BigDecimal unitCost = body.get("unitCost") != null
            ? new BigDecimal(String.valueOf(body.get("unitCost")))
            : unitPrice.multiply(BigDecimal.valueOf(0.65));
        p.setUnitPrice(unitPrice);
        p.setUnitCost(unitCost);
        p.setReorderLevel(Integer.parseInt(String.valueOf(body.getOrDefault("reorderLevel", 25))));
        p.setSafetyStock(Integer.parseInt(String.valueOf(body.getOrDefault("safetyStock", 15))));
        p.setReviewPeriodDays(Integer.parseInt(String.valueOf(body.getOrDefault("reviewPeriodDays", 7))));
        p.setActive(Boolean.parseBoolean(String.valueOf(body.getOrDefault("active", true))));
        p.setSupplier(supplier);

        Product saved = productRepository.save(p);

        int initialQty = body.get("initialQuantity") != null
            ? Integer.parseInt(String.valueOf(body.get("initialQuantity")))
            : 0;
        Long warehouseId = body.get("warehouseId") != null
            ? Long.valueOf(String.valueOf(body.get("warehouseId")))
            : warehouseRepository.findByActiveTrueOrderByNameAsc().stream().findFirst().map(Warehouse::getId).orElse(null);

        if (warehouseId != null) {
            Warehouse wh = warehouseRepository.findById(warehouseId).orElseThrow();
            Inventory inv = new Inventory();
            inv.setProduct(saved);
            inv.setWarehouse(wh);
            inv.setAvailableQty(Math.max(0, initialQty));
            inventoryRepository.save(inv);

            if (initialQty > 0) {
                StockMovement mov = new StockMovement();
                mov.setProduct(saved);
                mov.setWarehouse(wh);
                mov.setMovementType("RESTOCK");
                mov.setQuantityDelta(initialQty);
                mov.setBalanceAfter(initialQty);
                mov.setReferenceCode("INIT-" + saved.getSku());
                mov.setNotes("Initial catalog opening stock");
                mov.setPerformedBy(actorEmail);
                movementRepository.save(mov);
            }
        }

        auditService.log("PRODUCT_CREATED", "PRODUCT", String.valueOf(saved.getId()), "Created SKU " + saved.getSku());
        return toEnrichedMap(saved);
    }

    @Transactional
    public Map<String, Object> updateProduct(Long id, Map<String, Object> body) {
        Product p = productRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        if (body.get("name") != null) p.setName(String.valueOf(body.get("name")).trim());
        if (body.get("category") != null) p.setCategory(String.valueOf(body.get("category")).trim());
        if (body.get("description") != null) p.setDescription(String.valueOf(body.get("description")));
        if (body.get("unitPrice") != null) p.setUnitPrice(new BigDecimal(String.valueOf(body.get("unitPrice"))));
        if (body.get("unitCost") != null) p.setUnitCost(new BigDecimal(String.valueOf(body.get("unitCost"))));
        if (body.get("reorderLevel") != null) p.setReorderLevel(Integer.parseInt(String.valueOf(body.get("reorderLevel"))));
        if (body.get("safetyStock") != null) p.setSafetyStock(Integer.parseInt(String.valueOf(body.get("safetyStock"))));
        if (body.get("reviewPeriodDays") != null) p.setReviewPeriodDays(Integer.parseInt(String.valueOf(body.get("reviewPeriodDays"))));
        if (body.get("active") != null) p.setActive(Boolean.parseBoolean(String.valueOf(body.get("active"))));
        if (body.get("supplierId") != null) {
            Long sid = Long.valueOf(String.valueOf(body.get("supplierId")));
            Supplier sup = supplierRepository.findById(sid).orElseThrow(() -> new NoSuchElementException("Supplier not found"));
            p.setSupplier(sup);
        }

        Product saved = productRepository.save(p);
        auditService.log("PRODUCT_UPDATED", "PRODUCT", String.valueOf(saved.getId()), "Updated SKU " + saved.getSku());
        return toEnrichedMap(saved);
    }

    @Transactional
    public void archiveProduct(Long id) {
        Product p = productRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        p.setActive(false);
        productRepository.save(p);
        auditService.log("PRODUCT_ARCHIVED", "PRODUCT", String.valueOf(id), "Archived SKU " + p.getSku());
    }

    public Map<String, Object> toEnrichedMap(Product p) {
        List<Inventory> invList = inventoryRepository.findByProductId(p.getId());
        ForecastSummary summary = forecastRepository.findTopByProductIdOrderByGeneratedAtDesc(p.getId())
            .map(fc -> new ForecastSummary(fc.getDynamicRop(), fc.getPredictedDailyDemand(), fc.getModelUsed()))
            .orElse(null);
        return buildEnrichedMap(p, invList, summary);
    }

    private Map<String, Object> buildEnrichedMap(Product p, List<Inventory> invList, ForecastSummary latestFc) {
        int totalQty = invList.stream().mapToInt(Inventory::getAvailableQty).sum();
        int effectiveRop = (latestFc != null && latestFc.dynamicRop() != null)
            ? latestFc.dynamicRop()
            : p.getReorderLevel();
        boolean lowStock = totalQty <= effectiveRop;

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("sku", p.getSku());
        m.put("name", p.getName());
        m.put("category", p.getCategory());
        m.put("description", p.getDescription());
        m.put("unitCost", p.getUnitCost());
        m.put("unitPrice", p.getUnitPrice());
        m.put("reorderLevel", p.getReorderLevel());
        m.put("dynamicRop", effectiveRop);
        m.put("safetyStock", p.getSafetyStock());
        m.put("reviewPeriodDays", p.getReviewPeriodDays());
        m.put("abcClass", p.getAbcClass());
        m.put("xyzClass", p.getXyzClass());
        m.put("active", p.isActive());
        m.put("totalStock", totalQty);
        m.put("lowStock", lowStock);
        m.put("inventoryValue", p.getUnitCost().multiply(BigDecimal.valueOf(totalQty)));
        m.put("supplierId", p.getSupplier().getId());
        m.put("supplierCode", p.getSupplier().getSupplierCode());
        m.put("supplierName", p.getSupplier().getName());
        m.put("supplierLeadTimeDays", p.getSupplier().getLeadTimeDays());
        m.put("latestPredictedDailyDemand", latestFc != null ? latestFc.predictedDailyDemand() : null);
        m.put("latestModelUsed", latestFc != null ? latestFc.modelUsed() : null);
        m.put("warehouseBreakdown", invList.stream().map(i -> Map.of(
            "warehouseId", i.getWarehouse().getId(),
            "warehouseCode", i.getWarehouse().getCode(),
            "warehouseName", i.getWarehouse().getName(),
            "availableQty", i.getAvailableQty()
        )).toList());
        return m;
    }
}