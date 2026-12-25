package com.smartsupply.repository;

import com.smartsupply.entity.ReorderAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReorderAlertRepository extends JpaRepository<ReorderAlert, Long> {
    List<ReorderAlert> findAllByOrderByCreatedAtDesc();
    List<ReorderAlert> findByStatusOrderByCreatedAtDesc(String status);
    Optional<ReorderAlert> findTopByProductIdAndStatusInOrderByCreatedAtDesc(Long productId, List<String> statuses);
    long countByStatusIn(List<String> statuses);
}
