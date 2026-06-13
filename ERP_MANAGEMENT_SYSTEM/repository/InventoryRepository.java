package com.example.ERP_MANAGEMENT_SYSTEM.repository;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductProductId(Long productId);
}
