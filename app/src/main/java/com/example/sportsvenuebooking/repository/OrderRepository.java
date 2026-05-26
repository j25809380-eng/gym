package com.example.sportsvenuebooking.repository;

import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.utils.DateUtils;
import com.example.sportsvenuebooking.utils.IdGenerator;

import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    private final LocalJsonDataSource dataSource;

    public OrderRepository(LocalJsonDataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ===================== Inner Interfaces =====================

    public interface OrderListCallback {
        void onSuccess(List<Order> orders);
    }

    public interface OrderCallback {
        void onSuccess(Order order);
        void onError(String message);
    }

    // ===================== Methods =====================

    /**
     * Get all orders for a specific user.
     */
    public void getUserOrders(String userId, OrderListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Order> orders = dataSource.getOrders();
            List<Order> filtered = new ArrayList<>();
            for (Order order : orders) {
                if (order.getUserId().equals(userId)) {
                    filtered.add(order);
                }
            }
            callback.onSuccess(filtered);
        });
    }

    /**
     * Get all orders for a specific venue.
     */
    public void getOrdersByVenue(String venueId, OrderListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Order> orders = dataSource.getOrders();
            List<Order> filtered = new ArrayList<>();
            for (Order order : orders) {
                if (order.getVenueId().equals(venueId)) {
                    filtered.add(order);
                }
            }
            callback.onSuccess(filtered);
        });
    }

    /**
     * Get all orders.
     */
    public void getAllOrders(OrderListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Order> orders = dataSource.getOrders();
            callback.onSuccess(orders);
        });
    }

    /**
     * Create a new order: set ID, create time, PENDING status, persist to storage.
     */
    public void createOrder(Order order) {
        order.setId(IdGenerator.generateOrderId());
        order.setCreateTime(DateUtils.getNow());
        order.setStatus(OrderStatus.PENDING);

        List<Order> orders = dataSource.getOrders();
        if (orders == null) {
            orders = new ArrayList<>();
        }
        orders.add(order);
        dataSource.saveOrders(orders);
    }

    /**
     * Update order status. If transitioning to CONFIRMED, also set payTime.
     * @return true if order found and updated, false otherwise.
     */
    public boolean updateOrderStatus(String orderId, OrderStatus newStatus) {
        List<Order> orders = dataSource.getOrders();
        for (Order order : orders) {
            if (order.getId().equals(orderId)) {
                order.setStatus(newStatus);
                if (newStatus == OrderStatus.CONFIRMED) {
                    order.setPayTime(DateUtils.getNow());
                }
                dataSource.saveOrders(orders);
                return true;
            }
        }
        return false;
    }

    /**
     * Get a single order by its ID.
     */
    public void getOrderById(String orderId, OrderCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Order> orders = dataSource.getOrders();
            for (Order order : orders) {
                if (order.getId().equals(orderId)) {
                    callback.onSuccess(order);
                    return;
                }
            }
            callback.onError("订单不存在");
        });
    }
}
