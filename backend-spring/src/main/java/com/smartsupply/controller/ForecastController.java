package com.smartsupply.controller;

import com.smartsupply.service.ForecastService;
import com.smartsupply.service.MlClientService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/forecasts")
public class ForecastController {

    private final ForecastService forecastService;
    private final MlClientService mlClientService;

    public ForecastController(ForecastService forecastService, MlClientService mlClientService) {
        this.forecastService = forecastService;
        this.mlClientService = mlClientService;
    }

    @GetMapping("/ml-health")
    public Map<String, Object> mlHealth() {
        return mlClientService.checkHealth();
    }

    @PostMapping("/run/{productId}")
    public Map<String, Object> runForProduct(
        @PathVariable Long productId,
        @RequestParam(defaultValue = "30") int horizonDays,
        @RequestParam(defaultValue = "true") boolean includeChart
    ) {
        return forecastService.runForecastForProduct(productId, horizonDays, includeChart);
    }

    @PostMapping("/run-all")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> runAll(@RequestParam(defaultValue = "30") int horizonDays) {
        return forecastService.runBatchForecastAll(horizonDays);
    }

    @GetMapping("/latest")
    public List<Map<String, Object>> latestAll() {
        return forecastService.getLatestForecasts();
    }

    @GetMapping("/product/{productId}")
    public Map<String, Object> latestForProduct(@PathVariable Long productId) {
        return forecastService.getLatestForecastForProduct(productId);
    }

    @PostMapping("/abc-xyz")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Map<String, Object> runAbcXyz() {
        return forecastService.runAbcXyzClassification();
    }

    @GetMapping("/anomalies")
    public Map<String, Object> detectAnomalies() {
        return forecastService.detectAnomalies();
    }
}
