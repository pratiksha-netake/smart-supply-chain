package com.smartsupply.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "demand_forecasts", indexes = {
    @Index(name = "idx_forecasts_product_gen", columnList = "product_id, generated_at")
})
public class DemandForecast {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "forecast_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "horizon_days", nullable = false)
    private Integer horizonDays = 30;

    @Column(name = "predicted_daily_demand", nullable = false)
    private Double predictedDailyDemand;

    @Column(name = "predicted_total_demand", nullable = false)
    private Double predictedTotalDemand;

    @Column(name = "confidence_lower")
    private Double confidenceLower;

    @Column(name = "confidence_upper")
    private Double confidenceUpper;

    @Column(name = "dynamic_rop")
    private Integer dynamicRop;

    @Column(name = "computed_safety_stock")
    private Integer computedSafetyStock;

    @Column(name = "recommended_reorder_qty")
    private Integer recommendedReorderQty;

    @Column(name = "model_used", nullable = false, length = 64)
    private String modelUsed;

    private Double mae;
    private Double rmse;
    private Double mape;

    @Column(name = "r2_score")
    private Double r2Score;

    @Column(name = "cold_start_fallback", nullable = false)
    private boolean coldStartFallback = false;

    @Lob
    @Column(name = "model_comparison_json", columnDefinition = "LONGTEXT")
    private String modelComparisonJson;

    @Lob
    @Column(name = "feature_importance_json", columnDefinition = "LONGTEXT")
    private String featureImportanceJson;

    @Lob
    @Column(name = "forecast_series_json", columnDefinition = "LONGTEXT")
    private String forecastSeriesJson;

    @Lob
    @Column(name = "historical_series_json", columnDefinition = "LONGTEXT")
    private String historicalSeriesJson;

    @Lob
    @Column(name = "chart_base64", columnDefinition = "LONGTEXT")
    private String chartBase64;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public Integer getHorizonDays() { return horizonDays; }
    public void setHorizonDays(Integer horizonDays) { this.horizonDays = horizonDays; }
    public Double getPredictedDailyDemand() { return predictedDailyDemand; }
    public void setPredictedDailyDemand(Double predictedDailyDemand) { this.predictedDailyDemand = predictedDailyDemand; }
    public Double getPredictedTotalDemand() { return predictedTotalDemand; }
    public void setPredictedTotalDemand(Double predictedTotalDemand) { this.predictedTotalDemand = predictedTotalDemand; }
    public Double getConfidenceLower() { return confidenceLower; }
    public void setConfidenceLower(Double confidenceLower) { this.confidenceLower = confidenceLower; }
    public Double getConfidenceUpper() { return confidenceUpper; }
    public void setConfidenceUpper(Double confidenceUpper) { this.confidenceUpper = confidenceUpper; }
    public Integer getDynamicRop() { return dynamicRop; }
    public void setDynamicRop(Integer dynamicRop) { this.dynamicRop = dynamicRop; }
    public Integer getComputedSafetyStock() { return computedSafetyStock; }
    public void setComputedSafetyStock(Integer computedSafetyStock) { this.computedSafetyStock = computedSafetyStock; }
    public Integer getRecommendedReorderQty() { return recommendedReorderQty; }
    public void setRecommendedReorderQty(Integer recommendedReorderQty) { this.recommendedReorderQty = recommendedReorderQty; }
    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }
    public Double getMae() { return mae; }
    public void setMae(Double mae) { this.mae = mae; }
    public Double getRmse() { return rmse; }
    public void setRmse(Double rmse) { this.rmse = rmse; }
    public Double getMape() { return mape; }
    public void setMape(Double mape) { this.mape = mape; }
    public Double getR2Score() { return r2Score; }
    public void setR2Score(Double r2Score) { this.r2Score = r2Score; }
    public boolean isColdStartFallback() { return coldStartFallback; }
    public void setColdStartFallback(boolean coldStartFallback) { this.coldStartFallback = coldStartFallback; }
    public String getModelComparisonJson() { return modelComparisonJson; }
    public void setModelComparisonJson(String modelComparisonJson) { this.modelComparisonJson = modelComparisonJson; }
    public String getFeatureImportanceJson() { return featureImportanceJson; }
    public void setFeatureImportanceJson(String featureImportanceJson) { this.featureImportanceJson = featureImportanceJson; }
    public String getForecastSeriesJson() { return forecastSeriesJson; }
    public void setForecastSeriesJson(String forecastSeriesJson) { this.forecastSeriesJson = forecastSeriesJson; }
    public String getHistoricalSeriesJson() { return historicalSeriesJson; }
    public void setHistoricalSeriesJson(String historicalSeriesJson) { this.historicalSeriesJson = historicalSeriesJson; }
    public String getChartBase64() { return chartBase64; }
    public void setChartBase64(String chartBase64) { this.chartBase64 = chartBase64; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
