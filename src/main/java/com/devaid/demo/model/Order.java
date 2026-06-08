package com.devaid.demo.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Order {

    public enum Status { PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    private final String id;
    private final String userId;
    private final String productCode;
    private int quantity;
    private double totalAmount;
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Order(String userId, String productCode, int quantity, double unitPrice) {
        this.id = UUID.randomUUID().toString();
        this.userId = userId;
        this.productCode = productCode;
        this.quantity = quantity;
        this.totalAmount = quantity * unitPrice;
        this.status = Status.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getProductCode() { return productCode; }
    public int getQuantity() { return quantity; }
    public double getTotalAmount() { return totalAmount; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Order{id='" + id + "', userId='" + userId + "', product='" + productCode + "', status=" + status + "}";
    }
}
