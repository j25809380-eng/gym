package com.example.sportsvenuebooking.network;

import com.example.sportsvenuebooking.model.OrderStatus;

public class OrderStatusUpdate {
    private OrderStatus status;

    public OrderStatusUpdate(OrderStatus status) {
        this.status = status;
    }
}
