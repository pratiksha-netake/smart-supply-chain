package com.smartsupply.repository;

import com.smartsupply.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findBySupplierCodeIgnoreCase(String supplierCode);
    List<Supplier> findAllByOrderByNameAsc();
}
