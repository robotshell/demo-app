package com.devaid.demo.model;

import java.util.Objects;

public class Product {

    private final String code;
    private String name;
    private String description;
    private double price;
    private int stock;
    private boolean available;

    public Product(String code, String name, double price, int stock) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.available = stock > 0;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isAvailable() { return available; }

    public void setDescription(String description) { this.description = description; }
    public void setPrice(double price) { this.price = price; }

    public void reduceStock(int quantity) {
        if (quantity > this.stock) {
            throw new IllegalArgumentException("Stock insuficiente: disponible=" + this.stock + ", solicitado=" + quantity);
        }
        this.stock -= quantity;
        this.available = this.stock > 0;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        this.stock += quantity;
        this.available = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(code, product.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return "Product{code='" + code + "', name='" + name + "', price=" + price + ", stock=" + stock + "}";
    }
}
