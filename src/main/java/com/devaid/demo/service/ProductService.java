package com.devaid.demo.service;

import com.devaid.demo.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final List<Product> products = new ArrayList<>();

    public ProductService() {
        // Catálogo inicial de productos
        products.add(new Product("PROD-001", "Teclado Mecánico", 89.99, 50));
        products.add(new Product("PROD-002", "Ratón Inalámbrico", 45.00, 100));
        products.add(new Product("PROD-003", "Monitor 24\"", 249.99, 20));
        products.add(new Product("PROD-004", "Auriculares USB", 59.99, 35));
        products.add(new Product("PROD-005", "Webcam HD", 79.99, 0));
    }

    public Optional<Product> findByCode(String code) {
        return products.stream()
                .filter(p -> p.getCode().equals(code))
                .findFirst();
    }

    public List<Product> findAvailable() {
        return products.stream()
                .filter(Product::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    public Product addProduct(String code, String name, double price, int stock) {
        if (findByCode(code).isPresent()) {
            throw new IllegalStateException("Producto ya existe: " + code);
        }
        Product product = new Product(code, name, price, stock);
        products.add(product);
        logger.info("Producto añadido: {} - {}", code, name);
        return product;
    }

    public void reserveStock(String code, int quantity) {
        Product product = findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + code));

        if (!product.isAvailable()) {
            throw new IllegalStateException("Producto no disponible: " + code);
        }

        product.reduceStock(quantity);
        logger.info("Stock reservado: {} x{}", code, quantity);
    }

    public void restoreStock(String code, int quantity) {
        Product product = findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + code));
        product.addStock(quantity);
        logger.info("Stock restaurado: {} +{}", code, quantity);
    }

    public List<Product> searchByName(String keyword) {
        String lower = keyword.toLowerCase();
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }
}
