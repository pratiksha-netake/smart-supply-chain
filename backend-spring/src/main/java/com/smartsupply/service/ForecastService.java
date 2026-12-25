package com.smartsupply.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartsupply.entity.*;
import com.smartsupply.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ForecastService {

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final InventoryRepository inventoryRepository;
    private final DemandForecastRepository forecastRepository;
    private final ReorderAlertRepository alertRepository;
    private final MlClientService mlClientService;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public ForecastService(
        ProductRepository productRepository,
        SaleRepository saleRepository,
        InventoryRepository inventoryRepository,
        DemandForecastRepository forecastRepository,
        ReorderAlertRepository alertRepository,
        MlClientService mlClientService,
        AuditService auditService,
        ObjectMapper objectMapper
    ) {
        this.productRepository = productRepository;
        this.saleRepository = saleRepository;
        this.inventoryRepository = inventoryRepository;
        this.forecastRepository = forecastRepository;
        this.alertRepository = alertRepository;
        this.mlClientService = mlClientService;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> runForecastForProduct(Long productId, int horizonDays, boolean includeChart) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));

        int totalStock = inventoryRepository.getTotalAvailableQtyByProductId(product.getId());
        List<Object[]> dailyRows = saleRepository.findDailySalesSummaryByProductId(product.getId());

        List<Map<String, Object>> history = new ArrayList<>();
        for (Object[] row : dailyRows) {
            LocalDate dt = (LocalDate) row[0];
            Number qty = (Number) row[1];
            history.add(Map.of("sale_date", dt.toString(), "quantity", qty.doubleValue()));
        }

        double categoryAvgDaily = computeCategoryAverageDailyDemand(product.getCategory(), product.getId());

        Map<String, Object> mlPayload = new LinkedHashMap<>();
        mlPayload.put("product_id", product.getId());
        mlPayload.put("sku", product.getSku());
        mlPayload.put("product_name", product.getName());
        mlPayload.put("category", product.getCategory());
        mlPayload.put("current_stock", totalStock);
        mlPayload.put("lead_time_days", product.getSupplier().getLeadTimeDays());
        mlPayload.put("review_period_days", product.getReviewPeriodDays());
        mlPayload.put("base_safety_stock", product.getSafetyStock());
        mlPayload.put("static_reorder_level", product.getReorderLevel());
        mlPayload.put("horizon_days", Math.max(7, Math.min(180, horizonDays)));
        mlPayload.put("historical_sales", history);
        mlPayload.put("category_avg_daily_demand", categoryAvgDaily);
        mlPayload.put("include_matplotlib_chart", includeChart);

        Map<String, Object> mlResponse = mlClientService.requestForecast(mlPayload);
        Map<String, Object> reorder = (Map<String, Object>) mlResponse.get("reorder_decision");

        DemandForecast fc = new DemandForecast();
        fc.setProduct(product);
        fc.setHorizonDays(((Number) mlResponse.get("horizon_days")).intValue());
        fc.setPredictedDailyDemand(((Number) mlResponse.get("predicted_daily_demand")).doubleValue());
        fc.setPredictedTotalDemand(((Number) mlResponse.get("predicted_total_demand")).doubleValue());
        fc.setConfidenceLower(((Number) mlResponse.get("confidence_lower")).doubleValue());
        fc.setConfidenceUpper(((Number) mlResponse.get("confidence_upper")).doubleValue());
        fc.setDynamicRop(((Number) reorder.get("dynamic_rop")).intValue());
        fc.setComputedSafetyStock(((Number) reorder.get("computed_safety_stock")).intValue());
        fc.setRecommendedReorderQty(((Number) reorder.get("recommended_reorder_qty")).intValue());
        fc.setModelUsed(String.valueOf(mlResponse.get("model_used")));
        fc.setMae(((Number) mlResponse.get("mae")).doubleValue());
        fc.setRmse(((Number) mlResponse.get("rmse")).doubleValue());
        fc.setMape(((Number) mlResponse.get("mape")).doubleValue());
        fc.setR2Score(((Number) mlResponse.get("r2_score")).doubleValue());
        fc.setColdStartFallback(Boolean.TRUE.equals(mlResponse.get("cold_start_fallback")));
        fc.setChartBase64(mlResponse.get("chart_base64") != null ? String.valueOf(mlResponse.get("chart_base64")) : null);

        try {
            fc.setModelComparisonJson(objectMapper.writeValueAsString(mlResponse.get("model_comparison")));
            fc.setFeatureImportanceJson(objectMapper.writeValueAsString(mlResponse.get("feature_importance")));
            fc.setForecastSeriesJson(objectMapper.writeValueAsString(mlResponse.get("forecast_series")));
            fc.setHistoricalSeriesJson(objectMapper.writeValueAsString(mlResponse.get("historical_series")));
        } catch (Exception ignored) {}

        DemandForecast saved = forecastRepository.save(fc);

        // Sync Reorder Alert directly from AI Decision Engine
        boolean lowAlert = Boolean.TRUE.equals(reorder.get("low_stock_alert"));
        Optional<ReorderAlert> existingOpen = alertRepository.findTopByProductIdAndStatusInOrderByCreatedAtDesc(
            product.getId(), List.of("PENDING", "APPROVED", "ORDERED")
        );
        if (lowAlert) {
            ReorderAlert alert = existingOpen.orElseGet(ReorderAlert::new);
            alert.setProduct(product);
            alert.setCurrentQty(totalStock);
            alert.setReorderLevel(product.getReorderLevel());
            alert.setDynamicRop(saved.getDynamicRop());
            alert.setPredictedDemand(saved.getPredictedTotalDemand());
            alert.setRecommendedQty(Math.max(1, saved.getRecommendedReorderQty()));
            alert.setPriority(String.valueOf(reorder.getOrDefault("priority", "HIGH")));
            if (alert.getStatus() == null) alert.setStatus("PENDING");
            alert.setReason(String.valueOf(reorder.get("reason")));
            alertRepository.save(alert);
        } else if (existingOpen.isPresent() && "PENDING".equals(existingOpen.get().getStatus())) {
            ReorderAlert a = existingOpen.get();
            a.setStatus("RESOLVED");
            a.setResolvedAt(LocalDateTime.now());
            alertRepository.save(a);
        }

        auditService.log("ML_FORECAST_RUN", "DEMAND_FORECAST", String.valueOf(saved.getId()),
            String.format("SKU %s -> %s (Daily=%.2f, DynamicROP=%d, RecQty=%d)",
                product.getSku(), saved.getModelUsed(), saved.getPredictedDailyDemand(), saved.getDynamicRop(), saved.getRecommendedReorderQty()));

        return toDetailedForecastMap(saved, totalStock, reorder);
    }

    @Transactional
    public Map<String, Object> runBatchForecastAll(int horizonDays) {
        List<Product> activeProducts = productRepository.findAllByOrderByNameAsc().stream()
            .filter(Product::isActive).toList();
        List<Map<String, Object>> results = new ArrayList<>();
        int alerts = 0;
        for (Product p : activeProducts) {
            Map<String, Object> r = runForecastForProduct(p.getId(), horizonDays, false);
            results.add(r);
            if (Boolean.TRUE.equals(r.get("lowStockAlert"))) alerts++;
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalProcessed", results.size());
        summary.put("alertsTriggered", alerts);
        summary.put("forecasts", results);
        return summary;
    }

    public List<Map<String, Object>> getLatestForecasts() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Product p : productRepository.findAllByOrderByNameAsc()) {
            forecastRepository.findTopByProductIdOrderByGeneratedAtDesc(p.getId()).ifPresent(fc -> {
                int stock = inventoryRepository.getTotalAvailableQtyByProductId(p.getId());
                list.add(toDetailedForecastMap(fc, stock, null));
            });
        }
        return list;
    }

    public Map<String, Object> getLatestForecastForProduct(Long productId) {
        Product p = productRepository.findById(productId)
            .orElseThrow(() -> new NoSuchElementException("Product not found"));
        DemandForecast fc = forecastRepository.findTopByProductIdOrderByGeneratedAtDesc(productId)
            .orElse(null);
        if (fc == null) {
            return runForecastForProduct(productId, 30, true);
        }
        int stock = inventoryRepository.getTotalAvailableQtyByProductId(p.getId());
        return toDetailedForecastMap(fc, stock, null);
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> runAbcXyzClassification() {
        List<Product> products = productRepository.findAllByOrderByNameAsc();
        List<Map<String, Object>> inputs = new ArrayList<>();
        for (Product p : products) {
            List<Object[]> daily = saleRepository.findDailySalesSummaryByProductId(p.getId());
            List<Double> qtys = daily.stream().map(r -> ((Number) r[1]).doubleValue()).toList();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("product_id", p.getId());
            item.put("sku", p.getSku());
            item.put("product_name", p.getName());
            item.put("category", p.getCategory());
            item.put("unit_price", p.getUnitPrice().doubleValue());
            item.put("daily_quantities", qtys);
            inputs.add(item);
        }
        Map<String, Object> response = mlClientService.requestAbcXyz(Map.of("products", inputs));
        List<Map<String, Object>> classified = (List<Map<String, Object>>) response.getOrDefault("items", List.of());
        for (Map<String, Object> c : classified) {
            Long pid = ((Number) c.get("product_id")).longValue();
            productRepository.findById(pid).ifPresent(prod -> {
                prod.setAbcClass(String.valueOf(c.get("abc_class")));
                prod.setXyzClass(String.valueOf(c.get("xyz_class")));
                productRepository.save(prod);
            });
        }
        auditService.log("ABC_XYZ_COMPUTED", "ANALYTICS", "ALL", "Classified " + classified.size() + " SKUs via ML engine");
        return response;
    }

    public Map<String, Object> detectAnomalies() {
        List<Product> products = productRepository.findAllByOrderByNameAsc();
        List<Map<String, Object>> inputs = new ArrayList<>();
        for (Product p : products) {
            List<Object[]> daily = saleRepository.findDailySalesSummaryByProductId(p.getId());
            List<Map<String, Object>> pts = new ArrayList<>();
            for (Object[] r : daily) {
                pts.add(Map.of("sale_date", r[0].toString(), "quantity", ((Number) r[1]).doubleValue()));
            }
            inputs.add(Map.of(
                "product_id", p.getId(),
                "sku", p.getSku(),
                "product_name", p.getName(),
                "sales", pts
            ));
        }
        return mlClientService.requestAnomalies(Map.of("products", inputs));
    }

    private double computeCategoryAverageDailyDemand(String category, Long excludeProductId) {
        List<Product> peers = productRepository.findByCategoryIgnoreCase(category);
        double sumAvg = 0.0;
        int count = 0;
        for (Product peer : peers) {
            if (peer.getId().equals(excludeProductId)) continue;
            List<Object[]> rows = saleRepository.findDailySalesSummaryByProductId(peer.getId());
            if (rows.size() >= 14) {
                double avg = rows.stream().mapToDouble(r -> ((Number) r[1]).doubleValue()).average().orElse(0.0);
                sumAvg += avg;
                count++;
            }
        }
        return count > 0 ? Math.round((sumAvg / count) * 100.0) / 100.0 : 6.0;
    }

    private Map<String, Object> toDetailedForecastMap(DemandForecast fc, int currentStock, Map<String, Object> reorderOverride) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("forecastId", fc.getId());
        m.put("productId", fc.getProduct().getId());
        m.put("sku", fc.getProduct().getSku());
        m.put("productName", fc.getProduct().getName());
        m.put("category", fc.getProduct().getCategory());
        m.put("currentStock", currentStock);
        m.put("leadTimeDays", fc.getProduct().getSupplier().getLeadTimeDays());
        m.put("horizonDays", fc.getHorizonDays());
        m.put("predictedDailyDemand", fc.getPredictedDailyDemand());
        m.put("predictedTotalDemand", fc.getPredictedTotalDemand());
        m.put("confidenceLower", fc.getConfidenceLower());
        m.put("confidenceUpper", fc.getConfidenceUpper());
        m.put("dynamicRop", fc.getDynamicRop());
        m.put("computedSafetyStock", fc.getComputedSafetyStock());
        m.put("recommendedReorderQty", fc.getRecommendedReorderQty());
        m.put("lowStockAlert", fc.getDynamicRop() != null && currentStock <= fc.getDynamicRop());
        m.put("modelUsed", fc.getModelUsed());
        m.put("coldStartFallback", fc.isColdStartFallback());
        m.put("mae", fc.getMae());
        m.put("rmse", fc.getRmse());
        m.put("mape", fc.getMape());
        m.put("r2Score", fc.getR2Score());
        m.put("chartBase64", fc.getChartBase64());
        m.put("generatedAt", fc.getGeneratedAt());
        if (reorderOverride != null) {
            m.put("reorderDecision", reorderOverride);
        }
        try {
            if (fc.getModelComparisonJson() != null)
                m.put("modelComparison", objectMapper.readValue(fc.getModelComparisonJson(), new TypeReference<List<Map<String, Object>>>() {}));
            if (fc.getFeatureImportanceJson() != null)
                m.put("featureImportance", objectMapper.readValue(fc.getFeatureImportanceJson(), new TypeReference<Map<String, Object>>() {}));
            if (fc.getForecastSeriesJson() != null)
                m.put("forecastSeries", objectMapper.readValue(fc.getForecastSeriesJson(), new TypeReference<List<Map<String, Object>>>() {}));
            if (fc.getHistoricalSeriesJson() != null)
                m.put("historicalSeries", objectMapper.readValue(fc.getHistoricalSeriesJson(), new TypeReference<List<Map<String, Object>>>() {}));
        } catch (Exception ignored) {}
        return m;
    }
}
