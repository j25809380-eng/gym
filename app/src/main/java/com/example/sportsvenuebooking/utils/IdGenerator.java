package com.example.sportsvenuebooking.utils;

import java.util.UUID;

public class IdGenerator {
    public static String generateOrderId() {
        return "ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static String generateSessionId() {
        return "SES" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static String generateReviewId() {
        return "REV" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
