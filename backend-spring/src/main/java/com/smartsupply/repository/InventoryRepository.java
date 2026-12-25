package com.smartsupply.repository;

import com.smartsupply.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Override
    @EntityGraph(attributePaths = {"product", "warehouse"})
    List<Inventory> findAll();

    @Override
    @EntityGraph(attributePaths = {"product", "warehouse"})
    Page<Inventory> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"product", "warehouse"})
    Optional<Inventory> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    @EntityGraph(attributePaths = {"product", "warehouse"})
    List<Inventory> findByProductId(Long productId);

    @EntityGraph(attributePaths = {"product", "warehouse"})
    List<Inventory> findByWarehouseId(Long warehouseId);

    @EntityGraph(attributePaths = {"product", "warehouse"})
    Page<Inventory> findByWarehouseId(Long warehouseId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(i.availableQty), 0) FROM Inventory i WHERE i.product.id = :productId")
    Integer getTotalAvailableQtyByProductId(@Param("productId") Long productId);

    @Query("SELECT i.product.id, COALESCE(SUM(i.availableQty), 0) FROM Inventory i GROUP BY i.product.id")
    List<Object[]> getTotalAvailableQtyGroupedByProduct();
}