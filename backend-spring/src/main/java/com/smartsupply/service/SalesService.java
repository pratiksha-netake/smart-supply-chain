package com.smartsupply.service;

import com.smartsupply.entity.*;
import com.smartsupply.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Service
public class SalesService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository movementRepository;
    private final InventoryService inventoryService;
    private final AuditService auditService;

    public SalesService(
        SaleRepository saleRepository,
        ProductRepository productRepository,
        WarehouseRepository warehouseRepository,
        InventoryRepository inventoryRepository,
        StockMovementRepository movementRepository,
        InventoryService inventoryService,
        AuditService auditService
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.movementRepository = movementRepository;
        this.inventoryService = inventoryService;
        this.auditService = auditService;
    }

    public List<Map<String, Object>> listRecentSales(String query) {
        String q = query != null ? query.trim().toLowerCase() : "";
        return saleRepository.findTop200ByOrderBySaleDateDescIdDesc().stream()
            .filter(s -> q.isEmpty()
                || s.getSaleCode().toLowerCase().contains(q)
                || s.getProduct().getName().toLowerCase().contains(q)
                || s.getProduct().getSku().toLowerCase().contains(q)
                || s.getChannel().toLowerCase().contains(q))
            .map(this::toSaleMap)
            .toList();
    }

    @Transactional
    public Map<String, Object> recordSale(Long productId, Long warehouseId, int quantity, LocalDate saleDate, String channel, String actorEmail) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity sold must be >= 1");

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new NoSuchElementException("Product not found"));

        Warehouse warehouse = (warehouseId != null)
            ? warehouseRepository.findById(warehouseId).orElseThrow(() -> new NoSuchElementException("Warehouse not found"))
            : warehouseRepository.findByActiveTrueOrderByNameAsc().stream().findFirst().orElseThrow();

        Inventory inv = inventoryRepository.findByProductIdAndWarehouseId(productId, warehouse.getId())
            .orElseThrow(() -> new IllegalArgumentException("No stock record for " + product.getSku() + " at " + warehouse.getCode()));

        if (inv.getAvailableQty() < quantity) {
            throw new IllegalArgumentException("Insufficient stock at " + warehouse.getCode() + ". Available: " + inv.getAvailableQty());
        }

        inv.setAvailableQty(inv.getAvailableQty() - quantity);
        inventoryRepository.save(inv);

        String code = "SAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Sale sale = new Sale();
        sale.setSaleCode(code);
        sale.setProduct(product);
        sale.setWarehouse(warehouse);
        sale.setQuantitySold(quantity);
        sale.setUnitPrice(product.getUnitPrice());
        sale.setTotalAmount(product.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
        sale.setSaleDate(saleDate != null ? saleDate : LocalDate.now());
        sale.setChannel(channel != null && !channel.isBlank() ? channel.toUpperCase() : "STORE");
        sale.setRecordedBy(actorEmail);
        Sale saved = saleRepository.save(sale);

        StockMovement mov = new StockMovement();
        mov.setProduct(product);
        mov.setWarehouse(warehouse);
        mov.setMovementType("SALE");
        mov.setQuantityDelta(-quantity);
        mov.setBalanceAfter(inv.getAvailableQty());
        mov.setReferenceCode(code);
        mov.setNotes("Channel: " + sale.getChannel());
        mov.setPerformedBy(actorEmail);
        movementRepository.save(mov);

        inventoryService.evaluateAndTriggerReorderAlert(product, warehouse);
        auditService.log("SALE_RECORDED", "SALE", code,
            String.format("Sold %d x %s from %s (Total: %.2f)", quantity, product.getSku(), warehouse.getCode(), saved.getTotalAmount()));

        Map<String, Object> result = toSaleMap(saved);
        result.put("remainingWarehouseStock", inv.getAvailableQty());
        return result;
    }

    @Transactional
    public Map<String, Object> importHistoricalSalesCsv(MultipartFile file, String actorEmail) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded CSV file is empty");
        }
        int imported = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();

        Map<String, Product> skuCache = new HashMap<>();
        productRepository.findAll().forEach(p -> skuCache.put(p.getSku().toUpperCase(), p));
        Map<String, Warehouse> whCache = new HashMap<>();
        warehouseRepository.findAll().forEach(w -> whCache.put(w.getCode().toUpperCase(), w));
        Warehouse defaultWh = warehouseRepository.findByActiveTrueOrderByNameAsc().stream().findFirst().orElseThrow();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) throw new IllegalArgumentException("CSV has no header row");

            String line;
            int lineNum = 1;
            List<Sale> batch = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                if (parts.length < 4) {
                    skipped++;
                    if (errors.size() < 5) errors.add("Line " + lineNum + ": expected sku,warehouse_code,sale_date,quantity_sold[,channel]");
                    continue;
                }
                String sku = parts[0].trim().toUpperCase();
                String whCode = parts[1].trim().toUpperCase();
                String dateStr = parts[2].trim();
                String qtyStr = parts[3].trim();
                String channel = parts.length >= 5 ? parts[4].trim().toUpperCase() : "ONLINE";

                Product product = skuCache.get(sku);
                if (product == null) {
                    skipped++;
                    if (errors.size() < 5) errors.add("Line " + lineNum + ": unknown SKU " + sku);
                    continue;
                }
                Warehouse wh = whCache.getOrDefault(whCode, defaultWh);
                try {
                    int qty = Integer.parseInt(qtyStr);
                    LocalDate dt = LocalDate.parse(dateStr);
                    if (qty <= 0) { skipped++; continue; }

                    Sale s = new Sale();
                    s.setSaleCode("IMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    s.setProduct(product);
                    s.setWarehouse(wh);
                    s.setQuantitySold(qty);
                    s.setUnitPrice(product.getUnitPrice());
                    s.setTotalAmount(product.getUnitPrice().multiply(BigDecimal.valueOf(qty)));
                    s.setSaleDate(dt);
                    s.setChannel(channel);
                    s.setRecordedBy(actorEmail);
                    batch.add(s);
                    imported++;
                } catch (Exception ex) {
                    skipped++;
                    if (errors.size() < 5) errors.add("Line " + lineNum + ": " + ex.getMessage());
                }
            }
            if (!batch.isEmpty()) {
                saleRepository.saveAll(batch);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("CSV import failed: " + e.getMessage());
        }

        auditService.log("CSV_SALES_IMPORT", "SALE", "BULK",
            String.format("Imported %d historical sales rows (%d skipped)", imported, skipped));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("importedRows", imported);
        res.put("skippedRows", skipped);
        res.put("errors", errors);
        return res;
    }

    public Map<String, Object> toSaleMap(Sale s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("saleCode", s.getSaleCode());
        m.put("productId", s.getProduct().getId());
        m.put("sku", s.getProduct().getSku());
        m.put("productName", s.getProduct().getName());
        m.put("category", s.getProduct().getCategory());
        m.put("warehouseId", s.getWarehouse().getId());
        m.put("warehouseCode", s.getWarehouse().getCode());
        m.put("quantitySold", s.getQuantitySold());
        m.put("unitPrice", s.getUnitPrice());
        m.put("totalAmount", s.getTotalAmount());
        m.put("saleDate", s.getSaleDate());
        m.put("channel", s.getChannel());
        m.put("recordedBy", s.getRecordedBy());
        return m;
    }
}
