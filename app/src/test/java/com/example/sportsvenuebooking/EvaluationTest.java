package com.example.sportsvenuebooking;

import com.example.sportsvenuebooking.model.Review;

import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluationTest {

    @Test
    public void review_defaultConstructor_generatesReviewId() {
        Review review = new Review();
        assertNotNull("Review ID should be generated", review.getReviewId());
        assertTrue("Review ID should start with REV", review.getReviewId().startsWith("REV"));
        assertTrue("Review ID should have length > 3", review.getReviewId().length() > 3);
    }

    @Test
    public void review_differentInstances_haveDifferentIds() {
        Review r1 = new Review();
        Review r2 = new Review();
        assertNotEquals("Different reviews should have different IDs",
                r1.getReviewId(), r2.getReviewId());
    }

    @Test
    public void review_ratingAtLowerBound_isValid() {
        Review review = new Review();
        review.setRating(1.0f);
        assertTrue("Rating 1.0 should be valid", review.isValidRating());
    }

    @Test
    public void review_ratingAtUpperBound_isValid() {
        Review review = new Review();
        review.setRating(5.0f);
        assertTrue("Rating 5.0 should be valid", review.isValidRating());
    }

    @Test
    public void review_ratingBelow1_isInvalid() {
        Review review = new Review();
        review.setRating(0.5f);
        assertFalse("Rating below 1.0 should be invalid", review.isValidRating());
    }

    @Test
    public void review_ratingAbove5_isInvalid() {
        Review review = new Review();
        review.setRating(5.5f);
        assertFalse("Rating above 5.0 should be invalid", review.isValidRating());
    }

    @Test
    public void review_ratingAt3_isValid() {
        Review review = new Review();
        review.setRating(3.0f);
        assertTrue("Rating 3.0 should be valid", review.isValidRating());
    }

    @Test
    public void review_setAndGetOrderId_worksCorrectly() {
        Review review = new Review();
        review.setOrderId("ORD12345678");
        assertEquals("Order ID should match what was set", "ORD12345678", review.getOrderId());
    }

    @Test
    public void review_setAndGetVenueId_worksCorrectly() {
        Review review = new Review();
        review.setVenueId("V001");
        assertEquals("Venue ID should match", "V001", review.getVenueId());
    }

    @Test
    public void review_setAndGetUserId_worksCorrectly() {
        Review review = new Review();
        review.setUserId("U123");
        assertEquals("User ID should match", "U123", review.getUserId());
    }

    @Test
    public void review_setAndGetComment_worksCorrectly() {
        Review review = new Review();
        review.setComment("Great venue!");
        assertEquals("Comment should match", "Great venue!", review.getComment());
    }

    @Test
    public void review_setAndGetCreateTime_worksCorrectly() {
        Review review = new Review();
        review.setCreateTime("2026-05-23 10:30:00");
        assertEquals("Create time should match", "2026-05-23 10:30:00", review.getCreateTime());
    }

    @Test
    public void review_parameterizedConstructor_setsAllFields() {
        Review review = new Review("REV001", "ORD001", "VEN001", "USR001",
                4.5f, "Excellent", "2026-05-23 12:00:00");

        assertEquals("REV001", review.getReviewId());
        assertEquals("ORD001", review.getOrderId());
        assertEquals("VEN001", review.getVenueId());
        assertEquals("USR001", review.getUserId());
        assertEquals(4.5f, review.getRating(), 0.001);
        assertEquals("Excellent", review.getComment());
        assertEquals("2026-05-23 12:00:00", review.getCreateTime());
    }

    @Test
    public void review_negativeRating_isInvalid() {
        Review review = new Review();
        review.setRating(-1.0f);
        assertFalse("Negative rating should be invalid", review.isValidRating());
    }

    @Test
    public void review_zeroRating_isInvalid() {
        Review review = new Review();
        review.setRating(0.0f);
        assertFalse("Zero rating should be invalid", review.isValidRating());
    }

    @Test
    public void review_intermediateRating_isValid() {
        Review review = new Review();
        review.setRating(4.7f);
        assertTrue("Intermediate rating 4.7 should be valid", review.isValidRating());
    }
}
