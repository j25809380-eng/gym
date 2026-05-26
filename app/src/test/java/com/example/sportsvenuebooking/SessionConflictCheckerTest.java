package com.example.sportsvenuebooking;

import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.model.PaymentMethod;
import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.utils.SessionConflictChecker;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SessionConflictCheckerTest {

    private static final String FUTURE_DATE = "2027-06-15";

    // ===================== No conflict scenarios =====================

    @Test
    public void availableSessionWithNoUserOrders_returnsNull() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");
        List<Order> orders = Collections.emptyList();

        String result = SessionConflictChecker.check(session, orders);

        assertNull("Should be no conflict for available session with no orders", result);
    }

    @Test
    public void availableSessionWithNullOrders_returnsNull() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        String result = SessionConflictChecker.check(session, null);

        assertNull("Should be no conflict for available session with null orders", result);
    }

    @Test
    public void availableSessionWithNonOverlappingOrder_returnsNull() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        orders.add(new Order("O1", "U1", "S99", "V2", "羽毛球馆", "羽毛球",
                FUTURE_DATE, "08:00", "09:30", 50.0,
                OrderStatus.CONFIRMED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNull("Non-overlapping order should not cause conflict", result);
    }

    @Test
    public void availableSessionWithCancelledOrderAtSameTime_returnsNull() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        orders.add(new Order("O1", "U1", "S99", "V2", "羽毛球馆", "羽毛球",
                FUTURE_DATE, "10:00", "11:30", 50.0,
                OrderStatus.CANCELLED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNull("Cancelled order should not cause conflict", result);
    }

    @Test
    public void availableSessionWithRefundedOrderAtSameTime_returnsNull() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        orders.add(new Order("O1", "U1", "S99", "V2", "羽毛球馆", "羽毛球",
                FUTURE_DATE, "10:00", "11:30", 50.0,
                OrderStatus.REFUNDED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNull("Refunded order should not cause conflict", result);
    }

    @Test
    public void availableSessionWithOrderOnDifferentDate_returnsNull() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        orders.add(new Order("O1", "U1", "S99", "V2", "羽毛球馆", "羽毛球",
                "2027-07-01", "10:00", "11:30", 50.0,
                OrderStatus.CONFIRMED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNull("Order on different date should not cause conflict", result);
    }

    // ===================== Conflict scenarios =====================

    @Test
    public void fullyBookedSession_returnsErrorMessage() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 20, "AVAILABLE");

        String result = SessionConflictChecker.check(session, Collections.emptyList());

        assertNotNull("Should return error for fully booked session", result);
        assertTrue("Error should mention booking full", result.contains("约满"));
    }

    @Test
    public void sessionExceedingCapacity_returnsErrorMessage() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 25, "AVAILABLE");

        String result = SessionConflictChecker.check(session, Collections.emptyList());

        assertNotNull("Should return error when bookedCount exceeds totalCount", result);
    }

    @Test
    public void sessionWithFullStatus_returnsErrorMessage() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "FULL");

        String result = SessionConflictChecker.check(session, Collections.emptyList());

        assertNotNull("Should return error for FULL status session", result);
        assertTrue("Error should mention '已满'", result.contains("已满"));
    }

    @Test
    public void overlappingOrder_returnsConflictError() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        // This order overlaps: 10:30-12:00 overlaps with session 10:00-11:30
        orders.add(new Order("O1", "U1", "S99", "V2", "篮球场", "篮球",
                FUTURE_DATE, "10:30", "12:00", 50.0,
                OrderStatus.CONFIRMED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNotNull("Should detect overlapping order", result);
        assertTrue("Error should mention conflict", result.contains("冲突"));
    }

    @Test
    public void exactSameTimeOrder_returnsConflictError() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        orders.add(new Order("O1", "U1", "S99", "V2", "游泳馆", "游泳",
                FUTURE_DATE, "10:00", "11:30", 50.0,
                OrderStatus.CONFIRMED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNotNull("Should detect exactly overlapping order", result);
        assertTrue("Error should contain venue name", result.contains("游泳馆"));
    }

    @Test
    public void adjacentNonOverlappingOrder_returnsNull() {
        // Session: 10:00-11:30, Order: 11:30-13:00 — adjacent, not overlapping
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        orders.add(new Order("O1", "U1", "S99", "V2", "羽毛球馆", "羽毛球",
                FUTURE_DATE, "11:30", "13:00", 50.0,
                OrderStatus.CONFIRMED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNull("Adjacent non-overlapping order should not cause conflict", result);
    }

    // ===================== Mixed order statuses =====================

    @Test
    public void mixedOrders_cancelledIgnoredButConfirmedDetected() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        // Cancelled overlapping order — ignored
        orders.add(new Order("O1", "U1", "S99", "V2", "羽毛球馆", "羽毛球",
                FUTURE_DATE, "10:00", "11:30", 50.0,
                OrderStatus.CANCELLED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));
        // Confirmed non-overlapping order — no conflict
        orders.add(new Order("O2", "U1", "S98", "V3", "篮球场", "篮球",
                FUTURE_DATE, "14:00", "15:30", 50.0,
                OrderStatus.CONFIRMED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNull("Cancelled overlapping + non-overlapping confirmed should have no conflict", result);
    }

    @Test
    public void mixedOrders_confirmedOverlapDetected() {
        Session session = new Session("S1", "V1", FUTURE_DATE, "10:00",
                "11:30", 50.0, 20, 5, "AVAILABLE");

        List<Order> orders = new ArrayList<>();
        // Cancelled overlapping order — ignored
        orders.add(new Order("O1", "U1", "S99", "V2", "羽毛球馆", "羽毛球",
                FUTURE_DATE, "10:00", "11:30", 50.0,
                OrderStatus.CANCELLED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));
        // Confirmed overlapping order — should trigger conflict
        orders.add(new Order("O2", "U1", "S98", "V3", "网球馆", "网球",
                FUTURE_DATE, "10:00", "11:30", 50.0,
                OrderStatus.CONFIRMED, PaymentMethod.WECHAT,
                "2027-06-10 10:00:00", null));

        String result = SessionConflictChecker.check(session, orders);

        assertNotNull("Confirmed overlapping order should cause conflict", result);
        assertTrue("Error should contain the venue name of the conflicting order",
                result.contains("网球馆"));
    }
}
