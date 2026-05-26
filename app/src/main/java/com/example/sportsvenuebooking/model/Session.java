package com.example.sportsvenuebooking.model;

public class Session {

    private String id;
    private String venueId;
    private String date;
    private String startTime;
    private String endTime;
    private double price;
    private int totalCount;
    private int bookedCount;
    private String status;

    public Session() {
    }

    public Session(String id, String venueId, String date, String startTime,
                   String endTime, double price, int totalCount,
                   int bookedCount, String status) {
        this.id = id;
        this.venueId = venueId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.price = price;
        this.totalCount = totalCount;
        this.bookedCount = bookedCount;
        this.status = status;
    }

    public boolean isFull() {
        return bookedCount >= totalCount;
    }

    public boolean isAvailable() {
        return "AVAILABLE".equals(status) && !isFull();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVenueId() {
        return venueId;
    }

    public void setVenueId(String venueId) {
        this.venueId = venueId;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getBookedCount() {
        return bookedCount;
    }

    public void setBookedCount(int bookedCount) {
        this.bookedCount = bookedCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
