package com.example.sportsvenuebooking.model;

public enum OrderStatus {
    PENDING("待支付"),
    CONFIRMED("已确认"),
    USED("已使用"),
    CANCELLED("已取消"),
    REFUNDING("退款中"),
    REFUNDED("已退款");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
