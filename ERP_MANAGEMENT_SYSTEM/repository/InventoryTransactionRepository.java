package com.example.ERP_MANAGEMENT_SYSTEM.repository;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findAllByOrderByTransactionDateDesc();
    long countByProductSupplierSupplierIdAndTransactionType(
            Long supplierId, InventoryTransaction.TransactionType transactionType);
}
