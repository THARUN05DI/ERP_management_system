package com.example.ERP_MANAGEMENT_SYSTEM.repository;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByResolvedFalseOrderByAlertDateDesc();
    Optional<Alert> findFirstByProductProductIdAndResolvedFalse(Long productId);
    void deleteByProductProductId(Long productId);
}
