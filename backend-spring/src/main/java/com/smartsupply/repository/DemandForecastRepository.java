package com.smartsupply.repository;

import com.smartsupply.entity.DemandForecast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DemandForecastRepository extends JpaRepository<DemandForecast, Long> {
    Optional<DemandForecast> findTopByProductIdOrderByGeneratedAtDesc(Long productId);
    List<DemandForecast> findByProductIdOrderByGeneratedAtDesc(Long productId);
    List<DemandForecast> findTop50ByOrderByGeneratedAtDesc();

    @Query("""
        SELECT f.product.id, f.dynamicRop
        FROM DemandForecast f
        WHERE f.generatedAt = (
            SELECT MAX(f2.generatedAt) FROM DemandForecast f2 WHERE f2.product.id = f.product.id
        )
    """)
    List<Object[]> findLatestDynamicRopByProduct();

    @Query("""
        SELECT f.product.id, f.dynamicRop, f.predictedDailyDemand, f.modelUsed
        FROM DemandForecast f
        WHERE f.generatedAt = (
            SELECT MAX(f2.generatedAt) FROM DemandForecast f2 WHERE f2.product.id = f.product.id
        )
    """)
    List<Object[]> findLatestForecastSummaryByProduct();
}