package com.devaid.demo;

import com.devaid.demo.service.UserService;
import com.devaid.demo.service.OrderService;
import com.devaid.demo.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Iniciando aplicación de demostración");

        UserService userService = new UserService();
        OrderService orderService = new OrderService(userService);

        User user = userService.createUser("alice", "alice@ejemplo.com");
        logger.info("Usuario creado: {}", user.getUsername());

        orderService.placeOrder(user.getId(), "PROD-001", 3);
        orderService.placeOrder(user.getId(), "PROD-002", 1);

        logger.info("Órdenes creadas: {}", orderService.getOrderCount(user.getId()));
    }
}
