package com.example.ERP_MANAGEMENT_SYSTEM.service;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.Inventory;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.InventoryTransaction;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final UserRepository users;
    private final ProductRepository products;
    private final SupplierRepository suppliers;
    private final InventoryRepository inventory;
    private final AlertRepository alerts;
    private final InventoryTransactionRepository transactions;

    public ReportService(UserRepository users, ProductRepository products,
                         SupplierRepository suppliers, InventoryRepository inventory,
                         AlertRepository alerts, InventoryTransactionRepository transactions) {
        this.users = users;
        this.products = products;
        this.suppliers = suppliers;
        this.inventory = inventory;
        this.alerts = alerts;
        this.transactions = transactions;
    }

    public Map<String, Object> summary() {
        List<Inventory> stock = inventory.findAll();
        int units = stock.stream().mapToInt(Inventory::getQuantity).sum();
        BigDecimal value = stock.stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("users", users.count());
        result.put("products", products.count());
        result.put("suppliers", suppliers.count());
        result.put("stockUnits", units);
        result.put("inventoryValue", value);
        result.put("lowStockAlerts", alerts.findByResolvedFalseOrderByAlertDateDesc().size());
        return result;
    }

    public List<Map<String, Object>> supplierPerformance() {
        return suppliers.findAll().stream().map(supplier -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("supplierId", supplier.getSupplierId());
            row.put("supplierName", supplier.getSupplierName());
            row.put("productCount", products.countBySupplierSupplierId(supplier.getSupplierId()));
            row.put("purchaseTransactions", transactions
                    .countByProductSupplierSupplierIdAndTransactionType(
                            supplier.getSupplierId(),
                            InventoryTransaction.TransactionType.PURCHASE));
            return row;
        }).toList();
    }
}
