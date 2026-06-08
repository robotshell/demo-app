package com.devaid.demo.service;

import com.devaid.demo.model.Order;
import com.devaid.demo.model.Product;
import com.devaid.demo.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final List<Order> orders = new ArrayList<>();
    private final UserService userService;
    private final ProductService productService;

    public OrderService(UserService userService) {
        this.userService = userService;
        this.productService = new ProductService();
    }

    public Order placeOrder(String userId, String productCode, int quantity) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + userId));

        if (!user.isActive()) {
            throw new IllegalStateException("La cuenta del usuario no está activa");
        }

        Product product = productService.findByCode(productCode)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + productCode));

        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        productService.reserveStock(productCode, quantity);

        Order order = new Order(userId, productCode, quantity, product.getPrice());
        order.setStatus(Order.Status.CONFIRMED);
        orders.add(order);

        logger.info("Orden creada: {} para usuario {} - {} x{}", order.getId(), userId, productCode, quantity);
        return order;
    }

    public Optional<Order> findById(String orderId) {
        return orders.stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst();
    }

    public List<Order> getOrdersByUser(String userId) {
        return orders.stream()
                .filter(o -> o.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public long getOrderCount(String userId) {
        return orders.stream()
                .filter(o -> o.getUserId().equals(userId))
                .count();
    }

    public Order cancelOrder(String orderId) {
        Order order = findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada: " + orderId));

        if (order.getStatus() == Order.Status.SHIPPED || order.getStatus() == Order.Status.DELIVERED) {
            throw new IllegalStateException("No se puede cancelar una orden ya enviada");
        }

        productService.restoreStock(order.getProductCode(), order.getQuantity());
        order.setStatus(Order.Status.CANCELLED);

        logger.info("Orden cancelada: {}", orderId);
        return order;
    }

    public Order shipOrder(String orderId) {
        Order order = findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada: " + orderId));

        if (order.getStatus() != Order.Status.CONFIRMED) {
            throw new IllegalStateException("Solo se pueden enviar órdenes confirmadas");
        }

        order.setStatus(Order.Status.SHIPPED);
        logger.info("Orden enviada: {}", orderId);
        return order;
    }

    public List<Order> findByStatus(Order.Status status) {
        return orders.stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
    }

    public double getTotalRevenue() {
        return orders.stream()
                .filter(o -> o.getStatus() != Order.Status.CANCELLED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }
}
