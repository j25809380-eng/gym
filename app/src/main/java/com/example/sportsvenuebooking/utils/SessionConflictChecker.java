package com.example.sportsvenuebooking.utils;

import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.model.Session;

import java.util.List;

public class SessionConflictChecker {

    /**
     * Check whether the target session conflicts with the user's existing orders.
     *
     * @param targetSession the session the user wants to book
     * @param userOrders    the user's existing order list
     * @return null if no conflict, or an error message string describing the conflict
     */
    public static String check(Session targetSession, List<Order> userOrders) {
        // 1. Check if session is fully booked
        if (targetSession.isFull()) {
            return "该场次已约满";
        }

        // 2. Check if session status is FULL
        if ("FULL".equals(targetSession.getStatus())) {
            return "该场次已满";
        }

        // 3. Check if session has already passed
        if (DateUtils.isBeforeNow(targetSession.getDate(), targetSession.getStartTime())) {
            return "该场次已过期";
        }

        // 4. Check time overlap with existing non-cancelled/non-refunded orders
        if (userOrders != null) {
            String s1 = targetSession.getStartTime();
            String e1 = targetSession.getEndTime();
            String targetDate = targetSession.getDate();

            for (Order order : userOrders) {
                OrderStatus status = order.getStatus();
                if (status == OrderStatus.CANCELLED || status == OrderStatus.REFUNDED) {
                    continue;
                }

                // Only check orders on the same date
                if (!targetDate.equals(order.getDate())) {
                    continue;
                }

                String s2 = order.getStartTime();
                String e2 = order.getEndTime();

                // Time overlap condition: s1 < e2 && s2 < e1
                if (s1.compareTo(e2) < 0 && s2.compareTo(e1) < 0) {
                    return "该时段与您已有预约(" + order.getVenueName() + ")冲突";
                }
            }
        }

        return null; // No conflict
    }
}
