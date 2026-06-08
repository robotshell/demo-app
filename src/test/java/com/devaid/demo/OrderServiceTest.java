package com.devaid.demo;

import com.devaid.demo.model.Order;
import com.devaid.demo.model.User;
import com.devaid.demo.service.OrderService;
import com.devaid.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private UserService userService;
    private OrderService orderService;
    private User testUser;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        orderService = new OrderService(userService);
        testUser = userService.createUser("comprador", "comprador@ejemplo.com");
    }

    @Test
    void placeOrder_validData_createsOrder() {
        Order order = orderService.placeOrder(testUser.getId(), "PROD-001", 2);

        assertNotNull(order);
        assertNotNull(order.getId());
        assertEquals(testUser.getId(), order.getUserId());
        assertEquals("PROD-001", order.getProductCode());
        assertEquals(2, order.getQuantity());
        assertEquals(Order.Status.CONFIRMED, order.getStatus());
    }

    @Test
    void placeOrder_inactiveUser_throwsException() {
        userService.deactivateUser(testUser.getId());

        assertThrows(IllegalStateException.class,
                () -> orderService.placeOrder(testUser.getId(), "PROD-001", 1));
    }

    @Test
    void placeOrder_invalidProductCode_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.placeOrder(testUser.getId(), "INEXISTENTE", 1));
    }

    @Test
    void placeOrder_zeroQuantity_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.placeOrder(testUser.getId(), "PROD-001", 0));
    }

    @Test
    void placeOrder_unavailableProduct_throwsException() {
        // PROD-005 tiene stock 0
        assertThrows(IllegalStateException.class,
                () -> orderService.placeOrder(testUser.getId(), "PROD-005", 1));
    }

    @Test
    void cancelOrder_confirmedOrder_cancels() {
        Order order = orderService.placeOrder(testUser.getId(), "PROD-002", 1);
        assertEquals(Order.Status.CONFIRMED, order.getStatus());

        Order cancelled = orderService.cancelOrder(order.getId());

        assertEquals(Order.Status.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancelOrder_shippedOrder_throwsException() {
        Order order = orderService.placeOrder(testUser.getId(), "PROD-002", 1);
        orderService.shipOrder(order.getId());

        assertThrows(IllegalStateException.class,
                () -> orderService.cancelOrder(order.getId()));
    }

    @Test
    void shipOrder_confirmedOrder_ships() {
        Order order = orderService.placeOrder(testUser.getId(), "PROD-001", 1);

        Order shipped = orderService.shipOrder(order.getId());

        assertEquals(Order.Status.SHIPPED, shipped.getStatus());
    }

    @Test
    void getOrdersByUser_returnsOnlyUserOrders() {
        User other = userService.createUser("otro", "otro@ejemplo.com");

        orderService.placeOrder(testUser.getId(), "PROD-001", 1);
        orderService.placeOrder(testUser.getId(), "PROD-002", 2);
        orderService.placeOrder(other.getId(), "PROD-003", 1);

        List<Order> userOrders = orderService.getOrdersByUser(testUser.getId());
        assertEquals(2, userOrders.size());
    }

    @Test
    void getTotalRevenue_excludesCancelled() {
        Order o1 = orderService.placeOrder(testUser.getId(), "PROD-002", 1);  // 45.00
        Order o2 = orderService.placeOrder(testUser.getId(), "PROD-002", 1);  // 45.00
        orderService.cancelOrder(o2.getId());

        double revenue = orderService.getTotalRevenue();

        assertTrue(revenue > 0);
        assertEquals(45.00, revenue, 0.01);
    }
}
