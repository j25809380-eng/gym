package com.example.sportsvenuebooking.model;

public class Order {

    private String id;
    private String userId;
    private String sessionId;
    private String venueId;
    private String venueName;
    private String venueType;
    private String date;
    private String startTime;
    private String endTime;
    private double amount;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private String createTime;
    private String payTime;

    public Order() {
    }

    public Order(String id, String userId, String sessionId, String venueId,
                 String venueName, String venueType, String date,
                 String startTime, String endTime, double amount,
                 OrderStatus status, PaymentMethod paymentMethod,
                 String createTime, String payTime) {
        this.id = id;
        this.userId = userId;
        this.sessionId = sessionId;
        this.venueId = venueId;
        this.venueName = venueName;
        this.venueType = venueType;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.amount = amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.createTime = createTime;
        this.payTime = payTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getVenueId() {
        return venueId;
    }

    public void setVenueId(String venueId) {
        this.venueId = venueId;
    }

    public String getVenueName() {
        return venueName;
    }

    public void setVenueName(String venueName) {
        this.venueName = venueName;
    }

    public String getVenueType() {
        return venueType;
    }

    public void setVenueType(String venueType) {
        this.venueType = venueType;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPayTime() {
        return payTime;
    }

    public void setPayTime(String payTime) {
        this.payTime = payTime;
    }
}
