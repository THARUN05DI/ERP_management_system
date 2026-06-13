package com.example.ERP_MANAGEMENT_SYSTEM.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Transactions_ERP")
public class InventoryTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;
    private Integer quantity;
    private String reference;
    private LocalDateTime transactionDate;

    public enum TransactionType { PURCHASE, SALE }

    @PrePersist
    void created() {
        transactionDate = LocalDateTime.now();
    }

    public Long getTransactionId() { return transactionId; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
}
