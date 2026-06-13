package com.example.ERP_MANAGEMENT_SYSTEM.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Alerts_ERP")
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "alert_id")
    private Long alertId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;
    private String alertMessage;
    private LocalDateTime alertDate;
    private boolean resolved;

    @PrePersist
    void created() {
        alertDate = LocalDateTime.now();
    }

    public Long getAlertId() { return alertId; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getAlertMessage() { return alertMessage; }
    public void setAlertMessage(String alertMessage) { this.alertMessage = alertMessage; }
    public LocalDateTime getAlertDate() { return alertDate; }
    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) { this.resolved = resolved; }
}
