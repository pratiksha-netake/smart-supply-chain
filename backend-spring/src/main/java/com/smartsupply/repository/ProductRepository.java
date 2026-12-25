package com.smartsupply.repository;

import com.smartsupply.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySkuIgnoreCase(String sku);
    List<Product> findAllByOrderByNameAsc();
    List<Product> findBySupplierId(Long supplierId);
    List<Product> findByCategoryIgnoreCase(String category);
}
