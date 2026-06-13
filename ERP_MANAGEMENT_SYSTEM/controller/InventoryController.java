package com.example.ERP_MANAGEMENT_SYSTEM.controller;

import com.example.ERP_MANAGEMENT_SYSTEM.dto.StockTransactionRequest;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Alert;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.Inventory;
import com.example.ERP_MANAGEMENT_SYSTEM.entity.InventoryTransaction;
import com.example.ERP_MANAGEMENT_SYSTEM.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    @GetMapping("/inventory")
    public List<Inventory> inventory() { return service.findAll(); }

    @PutMapping("/inventory/{id}/location")
    public Inventory location(@PathVariable Long id, @RequestBody Map<String, String> request) {
        return service.updateLocation(id, request.get("warehouseLocation"));
    }

    @GetMapping("/inventory/count")
    public long count() { return service.count(); }

    @GetMapping("/transactions")
    public List<InventoryTransaction> transactions() { return service.transactions(); }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryTransaction transact(@Valid @RequestBody StockTransactionRequest request) {
        return service.transact(request);
    }

    @GetMapping("/alerts")
    public List<Alert> alerts() { return service.alerts(); }
}
