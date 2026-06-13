package com.example.ERP_MANAGEMENT_SYSTEM.repository;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    long countBySupplierSupplierId(Long supplierId);
}
