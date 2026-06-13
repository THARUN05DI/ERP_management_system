package com.example.ERP_MANAGEMENT_SYSTEM.service;

import com.example.ERP_MANAGEMENT_SYSTEM.dto.ProductRequest;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Alert;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Inventory;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Product;
import com.example.ERP_MANAGEMENT_SYSTEM.exception.ResourceNotFoundException;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.AlertRepository;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.InventoryRepository;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.ProductRepository;
import com.example.ERP_MANAGEMENT_SYSTEM.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;
    private final SupplierRepository supplierRepository;
    private final InventoryRepository inventoryRepository;
    private final AlertRepository alertRepository;

    public ProductService(ProductRepository repository, SupplierRepository supplierRepository,
                          InventoryRepository inventoryRepository, AlertRepository alertRepository) {
        this.repository = repository;
        this.supplierRepository = supplierRepository;
        this.inventoryRepository = inventoryRepository;
        this.alertRepository = alertRepository;
    }

    public List<Product> findAll() { return repository.findAll(); }
    public Product find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @Transactional
    public Product create(ProductRequest request) {
        Product product = apply(new Product(), request);
        product = repository.save(product);
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(0);
        inventory.setWarehouseLocation("Main Warehouse");
        inventory = inventoryRepository.save(inventory);
        synchronizeAlert(inventory);
        return product;
    }

    @Transactional
    public Product update(Long id, ProductRequest request) {
        Product product = repository.save(apply(find(id), request));
        inventoryRepository.findByProductProductId(id).ifPresent(this::synchronizeAlert);
        return product;
    }

    @Transactional
    public void delete(Long id) {
        alertRepository.deleteByProductProductId(id);
        inventoryRepository.findByProductProductId(id).ifPresent(inventoryRepository::delete);
        repository.delete(find(id));
    }

    public long count() { return repository.count(); }

    private Product apply(Product product, ProductRequest request) {
        product.setProductName(request.productName());
        product.setCategory(request.category());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setReorderLevel(request.reorderLevel());
        product.setSupplier(request.supplierId() == null ? null :
                supplierRepository.findById(request.supplierId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Supplier not found: " + request.supplierId())));
        return product;
    }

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
