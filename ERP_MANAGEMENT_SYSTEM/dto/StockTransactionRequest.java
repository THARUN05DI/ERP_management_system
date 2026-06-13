package com.example.ERP_MANAGEMENT_SYSTEM.dto;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.InventoryTransaction;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockTransactionRequest(
        @NotNull Long productId,
        @NotNull InventoryTransaction.TransactionType transactionType,
        @NotNull @Min(1) Integer quantity,
        String reference,
        String warehouseLocation) {
}
