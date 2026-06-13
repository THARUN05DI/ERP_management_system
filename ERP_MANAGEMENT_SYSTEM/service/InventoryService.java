package com.example.ERP_MANAGEMENT_SYSTEM.service;

import com.example.ERP_MANAGEMENT_SYSTEM.dto.StockTransactionRequest;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Alert;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Inventory;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.InventoryTransaction;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Product;
import com.example.ERP_MANAGEMENT_SYSTEM.exception.ResourceNotFoundException;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.AlertRepository;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.InventoryRepository;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.InventoryTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final ProductService productService;

    public InventoryService(InventoryRepository inventoryRepository,
                            InventoryTransactionRepository transactionRepository,
                            AlertRepository alertRepository, ProductService productService) {
        this.inventoryRepository = inventoryRepository;
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.productService = productService;
    }

    public List<Inventory> findAll() { return inventoryRepository.findAll(); }
    public List<InventoryTransaction> transactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc();
    }
    public List<Alert> alerts() {
        return alertRepository.findByResolvedFalseOrderByAlertDateDesc();
    }

    @Transactional
    public InventoryTransaction transact(StockTransactionRequest request) {
        Product product = productService.find(request.productId());
        Inventory inventory = inventoryRepository.findByProductProductId(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product: " + request.productId()));
        int current = inventory.getQuantity();
        int updated = request.transactionType() == InventoryTransaction.TransactionType.PURCHASE
                ? current + request.quantity()
                : current - request.quantity();
        if (updated < 0) {
            throw new IllegalStateException("Insufficient stock. Available quantity: " + current);
        }
        inventory.setQuantity(updated);
        if (request.warehouseLocation() != null && !request.warehouseLocation().isBlank()) {
            inventory.setWarehouseLocation(request.warehouseLocation().trim());
        }
        inventoryRepository.save(inventory);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(product);
        transaction.setTransactionType(request.transactionType());
        transaction.setQuantity(request.quantity());
        transaction.setReference(request.reference());
        transaction = transactionRepository.save(transaction);
        synchronizeAlert(inventory);
        return transaction;
    }

    @Transactional
    public Inventory updateLocation(Long id, String warehouseLocation) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found: " + id));
        inventory.setWarehouseLocation(warehouseLocation);
        return inventoryRepository.save(inventory);
    }

    public long count() { return inventoryRepository.count(); }

    private void synchronizeAlert(Inventory inventory) {
        Long productId = inventory.getProduct().getProductId();
        var openAlert = alertRepository.findFirstByProductProductIdAndResolvedFalse(productId);
        if (inventory.getQuantity() <= inventory.getProduct().getReorderLevel()) {
            if (openAlert.isEmpty()) {
                Alert alert = new Alert();
                alert.setProduct(inventory.getProduct());
                alert.setAlertMessage("Low stock: " + inventory.getProduct().getProductName()
                        + " has " + inventory.getQuantity() + " units remaining.");
                alertRepository.save(alert);
            }
        } else {
            openAlert.ifPresent(alert -> {
                alert.setResolved(true);
                alertRepository.save(alert);
            });
        }
    }
}
