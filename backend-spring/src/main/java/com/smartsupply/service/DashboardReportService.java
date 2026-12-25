package com.smartsupply.service;

import com.smartsupply.entity.*;
import com.smartsupply.repository.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardReportService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final SaleRepository saleRepository;
    private final ReorderAlertRepository alertRepository;
    private final PurchaseOrderRepository poRepository;
    private final DemandForecastRepository forecastRepository;
    private final MlClientService mlClientService;

    public DashboardReportService(
        ProductRepository productRepository,
        SupplierRepository supplierRepository,
        WarehouseRepository warehouseRepository,
        InventoryRepository inventoryRepository,
        SaleRepository saleRepository,
        ReorderAlertRepository alertRepository,
        PurchaseOrderRepository poRepository,
        DemandForecastRepository forecastRepository,
        MlClientService mlClientService
    ) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.saleRepository = saleRepository;
        this.alertRepository = alertRepository;
        this.poRepository = poRepository;
        this.forecastRepository = forecastRepository;
        this.mlClientService = mlClientService;
    }

    @Cacheable("dashboardSummary")
    public Map<String, Object> getDashboardSummary() {
        List<Product> products = productRepository.findAllByOrderByNameAsc();
        List<Supplier> suppliers = supplierRepository.findAll();
        List<Warehouse> warehouses = warehouseRepository.findByActiveTrueOrderByNameAsc();
        List<Sale> recentSales = saleRepository.findBySaleDateBetweenOrderBySaleDateAsc(
            LocalDate.now().minusMonths(6).withDayOfMonth(1), LocalDate.now()
        );

        // Batch load stock totals & lightweight forecast summaries (replaces 42+ N+1 queries with 2 queries)
        Map<Long, Integer> totalQtyByProduct = loadTotalQtyMap();
        Map<Long, Integer> dynamicRopByProduct = new HashMap<>();
        Set<Long> forecastedProductIds = new HashSet<>();
        for (Object[] row : forecastRepository.findLatestForecastSummaryByProduct()) {
            Long productId = ((Number) row[0]).longValue();
            forecastedProductIds.add(productId);
            if (row[1] != null) {
                dynamicRopByProduct.put(productId, ((Number) row[1]).intValue());
            }
        }

        int totalStockUnits = 0;
        int lowStockCount = 0;
        int healthyCount = 0;
        int outOfStockCount = 0;
        BigDecimal inventoryValuation = BigDecimal.ZERO;
        List<Map<String, Object>> lowStockList = new ArrayList<>();

        for (Product p : products) {
            int qty = totalQtyByProduct.getOrDefault(p.getId(), 0);
            int rop = dynamicRopByProduct.getOrDefault(p.getId(), p.getReorderLevel());
            totalStockUnits += qty;
            inventoryValuation = inventoryValuation.add(p.getUnitCost().multiply(BigDecimal.valueOf(qty)));
            if (qty == 0) {
                outOfStockCount++;
                lowStockCount++;
            } else if (qty <= rop) {
                lowStockCount++;
            } else {
                healthyCount++;
            }
            if (qty <= rop) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("productId", p.getId());
                row.put("sku", p.getSku());
                row.put("name", p.getName());
                row.put("category", p.getCategory());
                row.put("availableQty", qty);
                row.put("reorderLevel", p.getReorderLevel());
                row.put("dynamicRop", rop);
                row.put("supplierName", p.getSupplier().getName());
                lowStockList.add(row);
            }
        }

        // Monthly Sales Trend (last 6 months)
        Map<YearMonth, BigDecimal> monthlyRev = new TreeMap<>();
        Map<YearMonth, Integer> monthlyUnits = new TreeMap<>();
        Map<String, BigDecimal> categoryRev = new LinkedHashMap<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalUnitsSold = 0;

        for (Sale s : recentSales) {
            YearMonth ym = YearMonth.from(s.getSaleDate());
            monthlyRev.merge(ym, s.getTotalAmount(), BigDecimal::add);
            monthlyUnits.merge(ym, s.getQuantitySold(), Integer::sum);
            categoryRev.merge(s.getProduct().getCategory(), s.getTotalAmount(), BigDecimal::add);
            totalRevenue = totalRevenue.add(s.getTotalAmount());
            totalUnitsSold += s.getQuantitySold();
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        List<String> monthLabels = new ArrayList<>();
        List<BigDecimal> monthAmounts = new ArrayList<>();
        List<Integer> monthQtys = new ArrayList<>();
        for (Map.Entry<YearMonth, BigDecimal> e : monthlyRev.entrySet()) {
            monthLabels.add(e.getKey().format(fmt));
            monthAmounts.add(e.getValue());
            monthQtys.add(monthlyUnits.getOrDefault(e.getKey(), 0));
        }

        long pendingAlerts = alertRepository.countByStatusIn(List.of("PENDING", "APPROVED"));
        long openPos = poRepository.findAll().stream()
            .filter(po -> !"RECEIVED".equals(po.getStatus()) && !"CANCELLED".equals(po.getStatus())).count();
        long productsWithForecast = products.stream()
            .filter(p -> forecastedProductIds.contains(p.getId())).count();
        int forecastReadinessPct = products.isEmpty() ? 0 : (int) Math.round((productsWithForecast * 100.0) / products.size());

        List<Map<String, Object>> recentActivity = saleRepository.findTop200ByOrderBySaleDateDescIdDesc().stream()
            .limit(10)
            .map(s -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("saleCode", s.getSaleCode());
                m.put("sku", s.getProduct().getSku());
                m.put("productName", s.getProduct().getName());
                m.put("warehouseCode", s.getWarehouse().getCode());
                m.put("saleDate", s.getSaleDate());
                m.put("quantitySold", s.getQuantitySold());
                m.put("totalAmount", s.getTotalAmount());
                m.put("channel", s.getChannel());
                return m;
            }).toList();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalProducts", products.size());
        out.put("totalSuppliers", suppliers.size());
        out.put("totalWarehouses", warehouses.size());
        out.put("currentStockUnits", totalStockUnits);
        out.put("inventoryValuation", inventoryValuation);
        out.put("lowStockCount", lowStockCount);
        out.put("healthyStockCount", healthyCount);
        out.put("outOfStockCount", outOfStockCount);
        out.put("pendingAlertsCount", pendingAlerts);
        out.put("openPurchaseOrdersCount", openPos);
        out.put("sixMonthRevenue", totalRevenue);
        out.put("sixMonthUnitsSold", totalUnitsSold);
        out.put("forecastReadinessPct", Math.max(forecastReadinessPct, productsWithForecast > 0 ? forecastReadinessPct : 0));
        out.put("forecastedProductsCount", productsWithForecast);
        out.put("mlHealth", mlClientService.checkHealth());
        out.put("monthlySales", Map.of("labels", monthLabels, "revenues", monthAmounts, "units", monthQtys));
        out.put("categoryRevenue", categoryRev);
        out.put("lowStockItems", lowStockList);
        out.put("recentActivity", recentActivity);
        return out;
    }

    @Transactional(readOnly = true)
    public String exportInventoryCsv() {
        Map<Long, Integer> totalQtyByProduct = loadTotalQtyMap();
        StringBuilder sb = new StringBuilder("SKU,Product Name,Category,Warehouse,Available Qty,Reorder Level,Unit Cost,Unit Price,ABC-XYZ,Status\n");
        for (Inventory inv : inventoryRepository.findAll()) {
            Product p = inv.getProduct();
            int total = totalQtyByProduct.getOrDefault(p.getId(), inv.getAvailableQty());
            String status = total <= p.getReorderLevel() ? "LOW_STOCK" : "HEALTHY";
            sb.append(String.format("%s,\"%s\",\"%s\",%s,%d,%d,%.2f,%.2f,%s%s,%s\n",
                p.getSku(), p.getName().replace("\"", "'"), p.getCategory(),
                inv.getWarehouse().getCode(), inv.getAvailableQty(), p.getReorderLevel(),
                p.getUnitCost(), p.getUnitPrice(), p.getAbcClass(), p.getXyzClass(), status));
        }
        return sb.toString();
    }

    public String exportSalesCsv() {
        StringBuilder sb = new StringBuilder("Sale Code,SKU,Product Name,Warehouse,Sale Date,Quantity Sold,Unit Price,Total Amount,Channel\n");
        for (Sale s : saleRepository.findTop200ByOrderBySaleDateDescIdDesc()) {
            sb.append(String.format("%s,%s,\"%s\",%s,%s,%d,%.2f,%.2f,%s\n",
                s.getSaleCode(), s.getProduct().getSku(), s.getProduct().getName().replace("\"", "'"),
                s.getWarehouse().getCode(), s.getSaleDate(), s.getQuantitySold(),
                s.getUnitPrice(), s.getTotalAmount(), s.getChannel()));
        }
        return sb.toString();
    }

    public String exportForecastsCsv() {
        StringBuilder sb = new StringBuilder("SKU,Product Name,Model Used,Horizon Days,Predicted Daily,Predicted Total,Dynamic ROP,Recommended Reorder Qty,MAE,RMSE,MAPE %,Cold Start,Generated At\n");
        for (DemandForecast fc : forecastRepository.findTop50ByOrderByGeneratedAtDesc()) {
            sb.append(String.format("%s,\"%s\",\"%s\",%d,%.2f,%.2f,%d,%d,%.3f,%.3f,%.2f,%s,%s\n",
                fc.getProduct().getSku(), fc.getProduct().getName().replace("\"", "'"), fc.getModelUsed(),
                fc.getHorizonDays(), fc.getPredictedDailyDemand(), fc.getPredictedTotalDemand(),
                fc.getDynamicRop() != null ? fc.getDynamicRop() : 0,
                fc.getRecommendedReorderQty() != null ? fc.getRecommendedReorderQty() : 0,
                fc.getMae() != null ? fc.getMae() : 0.0,
                fc.getRmse() != null ? fc.getRmse() : 0.0,
                fc.getMape() != null ? fc.getMape() : 0.0,
                fc.isColdStartFallback(), fc.getGeneratedAt()));
        }
        return sb.toString();
    }

    private Map<Long, Integer> loadTotalQtyMap() {
        Map<Long, Integer> map = new HashMap<>();
        for (Object[] row : inventoryRepository.getTotalAvailableQtyGroupedByProduct()) {
            map.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
        }
        return map;
    }
}