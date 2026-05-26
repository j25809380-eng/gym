package com.example.sportsvenuebooking.model;

import java.util.UUID;

public class Review {
    private String reviewId;
    private String orderId;
    private String venueId;
    private String userId;
    private float rating;
    private String comment;
    private String createTime;

    public Review() {
        this.reviewId = "REV" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Review(String reviewId, String orderId, String venueId, String userId,
                  float rating, String comment, String createTime) {
        this.reviewId = reviewId;
        this.orderId = orderId;
        this.venueId = venueId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
        this.createTime = createTime;
    }

    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getVenueId() { return venueId; }
    public void setVenueId(String venueId) { this.venueId = venueId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    /**
     * Check whether the rating is valid (between 1 and 5 inclusive).
     */
    public boolean isValidRating() {
        return rating >= 1.0f && rating <= 5.0f;
    }
}
