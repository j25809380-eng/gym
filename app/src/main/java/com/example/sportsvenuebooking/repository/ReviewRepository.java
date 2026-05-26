package com.example.sportsvenuebooking.repository;

import com.example.sportsvenuebooking.model.Review;
import com.example.sportsvenuebooking.utils.DateUtils;
import com.example.sportsvenuebooking.utils.IdGenerator;

import java.util.ArrayList;
import java.util.List;

public class ReviewRepository {

    private final LocalJsonDataSource dataSource;

    public ReviewRepository(LocalJsonDataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ===================== Inner Interfaces =====================

    public interface ReviewListCallback {
        void onSuccess(List<Review> reviews);
    }

    public interface ReviewCallback {
        void onSuccess(Review review);
        void onError(String message);
    }

    // ===================== Methods =====================

    /**
     * Get all reviews for a specific venue.
     */
    public void getReviewsByVenue(String venueId, ReviewListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Review> reviews = dataSource.getReviews();
            List<Review> filtered = new ArrayList<>();
            for (Review review : reviews) {
                if (review.getVenueId().equals(venueId)) {
                    filtered.add(review);
                }
            }
            callback.onSuccess(filtered);
        });
    }

    /**
     * Submit a new review: generate ID, set createTime, persist to storage.
     */
    public void submitReview(Review review, ReviewCallback callback) {
        dataSource.simulateDelay(() -> {
            review.setReviewId(IdGenerator.generateReviewId());
            review.setCreateTime(DateUtils.getNow());

            List<Review> reviews = dataSource.getReviews();
            if (reviews == null) {
                reviews = new ArrayList<>();
            }
            reviews.add(review);
            dataSource.saveReviews(reviews);

            callback.onSuccess(review);
        });
    }

    /**
     * Get all reviews written by a specific user.
     */
    public void getUserReviews(String userId, ReviewListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Review> reviews = dataSource.getReviews();
            List<Review> filtered = new ArrayList<>();
            for (Review review : reviews) {
                if (review.getUserId().equals(userId)) {
                    filtered.add(review);
                }
            }
            callback.onSuccess(filtered);
        });
    }
}
