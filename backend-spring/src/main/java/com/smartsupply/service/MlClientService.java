package com.smartsupply.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Service
public class MlClientService {

    private static final Logger log = LoggerFactory.getLogger(MlClientService.class);

    private final RestTemplate restTemplate;
    private final String mlBaseUrl;

    public MlClientService(
        RestTemplate restTemplate,
        @Value("${smartsupply.ml.base-url:http://localhost:8001}") String mlBaseUrl
    ) {
        this.restTemplate = restTemplate;
        this.mlBaseUrl = mlBaseUrl.endsWith("/") ? mlBaseUrl.substring(0, mlBaseUrl.length() - 1) : mlBaseUrl;
    }

    @CircuitBreaker(name = "mlService", fallbackMethod = "healthFallback")
    public Map<String, Object> checkHealth() {
        ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
            mlBaseUrl + "/health",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<>() {}
        );
        if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
            return resp.getBody();
        }
        throw new IllegalStateException("ML health endpoint returned " + resp.getStatusCode());
    }

    @CircuitBreaker(name = "mlService", fallbackMethod = "forecastFallback")
    @Retry(name = "mlService")
    public Map<String, Object> requestForecast(Map<String, Object> payload) {
        return postJson("/api/ml/forecast", payload);
    }

    @CircuitBreaker(name = "mlService", fallbackMethod = "abcXyzFallback")
    @Retry(name = "mlService")
    public Map<String, Object> requestAbcXyz(Map<String, Object> payload) {
        return postJson("/api/ml/analytics/abc-xyz", payload);
    }

    @CircuitBreaker(name = "mlService", fallbackMethod = "anomaliesFallback")
    @Retry(name = "mlService")
    public Map<String, Object> requestAnomalies(Map<String, Object> payload) {
        return postJson("/api/ml/analytics/anomalies", payload);
    }

    private Map<String, Object> postJson(String path, Map<String, Object> payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            mlBaseUrl + path,
            HttpMethod.POST,
            entity,
            new ParameterizedTypeReference<>() {}
        );
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("ML service returned status " + response.getStatusCode());
        }
        return response.getBody();
    }

    // ==================== Resilience4j Fallback Methods ====================

    private Map<String, Object> healthFallback(Throwable t) {
        log.warn("Resilience4j healthFallback triggered for ML service: {}", t.getMessage());
        Map<String, Object> down = new LinkedHashMap<>();
        down.put("status", "DEGRADED_FALLBACK");
        down.put("service", "smart-supply-ml-engine");
        down.put("message", "Python ML unreachable — Resilience4j fallback active (" + t.getClass().getSimpleName() + ")");
        return down;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> forecastFallback(Map<String, Object> payload, Throwable t) {
        log.warn("Resilience4j forecastFallback triggered for SKU {}: {}", payload.get("sku"), t.getMessage());

        int horizonDays = ((Number) payload.getOrDefault("horizon_days", 30)).intValue();
        int currentStock = ((Number) payload.getOrDefault("current_stock", 0)).intValue();
        int leadTimeDays = Math.max(1, ((Number) payload.getOrDefault("lead_time_days", 7)).intValue());
        int reviewPeriodDays = Math.max(1, ((Number) payload.getOrDefault("review_period_days", 7)).intValue());
        int baseSafetyStock = ((Number) payload.getOrDefault("base_safety_stock", 15)).intValue();
        double categoryAvg = ((Number) payload.getOrDefault("category_avg_daily_demand", 5.0)).doubleValue();

        List<Map<String, Object>> history = (List<Map<String, Object>>) payload.getOrDefault("historical_sales", List.of());
        double avgDaily = categoryAvg;
        if (!history.isEmpty()) {
            int window = Math.min(14, history.size());
            double sum = 0.0;
            for (int i = history.size() - window; i < history.size(); i++) {
                sum += ((Number) history.get(i).getOrDefault("quantity", 0)).doubleValue();
            }
            avgDaily = Math.max(0.5, sum / window);
        }
        avgDaily = Math.round(avgDaily * 100.0) / 100.0;

        double predictedTotal = Math.round(avgDaily * horizonDays * 10.0) / 10.0;
        double confLower = Math.round(predictedTotal * 0.85 * 10.0) / 10.0;
        double confUpper = Math.round(predictedTotal * 1.15 * 10.0) / 10.0;
        int computedSafety = Math.max(baseSafetyStock, (int) Math.ceil(avgDaily * 3.0));
        int dynamicRop = (int) Math.ceil(avgDaily * leadTimeDays) + computedSafety;
        int recommendedQty = Math.max(0, (int) Math.ceil(avgDaily * (leadTimeDays + reviewPeriodDays) + computedSafety - currentStock));
        boolean lowStockAlert = currentStock <= dynamicRop;

        List<Map<String, Object>> forecastSeries = new ArrayList<>();
        LocalDate start = LocalDate.now().plusDays(1);
        for (int i = 0; i < horizonDays; i++) {
            Map<String, Object> pt = new LinkedHashMap<>();
            pt.put("date", start.plusDays(i).toString());
            pt.put("predicted", avgDaily);
            pt.put("lower", Math.round(avgDaily * 0.85 * 100.0) / 100.0);
            pt.put("upper", Math.round(avgDaily * 1.15 * 100.0) / 100.0);
            forecastSeries.add(pt);
        }

        Map<String, Object> reorderDecision = new LinkedHashMap<>();
        reorderDecision.put("dynamic_rop", dynamicRop);
        reorderDecision.put("computed_safety_stock", computedSafety);
        reorderDecision.put("recommended_reorder_qty", recommendedQty);
        reorderDecision.put("low_stock_alert", lowStockAlert);
        reorderDecision.put("priority", currentStock == 0 ? "CRITICAL" : (lowStockAlert ? "HIGH" : "OK"));
        reorderDecision.put("reason", String.format(
            "Resilience4j fallback forecast (14-day moving average = %.2f/day, Lead = %dd, ROP = %d). Python ML offline.",
            avgDaily, leadTimeDays, dynamicRop
        ));

        Map<String, Object> fallback = new LinkedHashMap<>();
        fallback.put("horizon_days", horizonDays);
        fallback.put("predicted_daily_demand", avgDaily);
        fallback.put("predicted_total_demand", predictedTotal);
        fallback.put("confidence_lower", confLower);
        fallback.put("confidence_upper", confUpper);
        fallback.put("model_used", "Resilience4j-MovingAverage-Fallback");
        fallback.put("mae", 0.0);
        fallback.put("rmse", 0.0);
        fallback.put("mape", 0.0);
        fallback.put("r2_score", 0.0);
        fallback.put("cold_start_fallback", true);
        fallback.put("chart_base64", null);
        fallback.put("model_comparison", List.of(Map.of(
            "model", "Resilience4j-MovingAverage-Fallback",
            "mae", 0.0, "rmse", 0.0, "mape", 0.0, "r2", 0.0
        )));
        fallback.put("feature_importance", Map.of("moving_average_14d", 1.0));
        fallback.put("forecast_series", forecastSeries);
        fallback.put("historical_series", history);
        fallback.put("reorder_decision", reorderDecision);
        return fallback;
    }

    private Map<String, Object> abcXyzFallback(Map<String, Object> payload, Throwable t) {
        log.warn("Resilience4j abcXyzFallback triggered: {}", t.getMessage());
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("items", List.of());
        res.put("fallback", true);
        res.put("message", "Python ML service temporarily unavailable; existing ABC-XYZ classifications preserved.");
        return res;
    }

    private Map<String, Object> anomaliesFallback(Map<String, Object> payload, Throwable t) {
        log.warn("Resilience4j anomaliesFallback triggered: {}", t.getMessage());
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("anomalies", List.of());
        res.put("total_anomalies", 0);
        res.put("fallback", true);
        res.put("message", "Python ML service temporarily unavailable; anomaly scan deferred.");
        return res;
    }
}