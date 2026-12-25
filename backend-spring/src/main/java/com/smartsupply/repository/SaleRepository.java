package com.smartsupply.repository;

import com.smartsupply.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findTop200ByOrderBySaleDateDescIdDesc();
    List<Sale> findByProductIdOrderBySaleDateAsc(Long productId);
    List<Sale> findBySaleDateBetweenOrderBySaleDateAsc(LocalDate start, LocalDate end);

    @Query("SELECT s.saleDate, SUM(s.quantitySold) FROM Sale s WHERE s.product.id = :productId GROUP BY s.saleDate ORDER BY s.saleDate ASC")
    List<Object[]> findDailySalesSummaryByProductId(@Param("productId") Long productId);
}
