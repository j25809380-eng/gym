package com.example.sportsvenuebooking;

import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.utils.OrderStateMachine;
import com.example.sportsvenuebooking.utils.OrderStateMachine.Action;

import org.junit.Test;

import static org.junit.Assert.*;

public class OrderStateMachineTest {

    @Test
    public void pendingOrder_canPay_transitionsToConfirmed() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);

        boolean result = OrderStateMachine.transition(order, Action.PAY);

        assertTrue("Transition should succeed", result);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    public void pendingOrder_pay_setsPayTime() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);

        OrderStateMachine.transition(order, Action.PAY);

        assertNotNull("Pay time should be set after PAY action", order.getPayTime());
    }

    @Test
    public void pendingOrder_canCancel_transitionsToCancelled() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);

        boolean result = OrderStateMachine.transition(order, Action.CANCEL);

        assertTrue(result);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    public void confirmedOrder_cannotPay_returnsFalse() {
        Order order = new Order();
        order.setStatus(OrderStatus.CONFIRMED);

        boolean result = OrderStateMachine.transition(order, Action.PAY);

        assertFalse("Should not allow pay on confirmed order", result);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    public void cancelledOrder_cannotCancel_returnsFalse() {
        Order order = new Order();
        order.setStatus(OrderStatus.CANCELLED);

        boolean result = OrderStateMachine.transition(order, Action.CANCEL);

        assertFalse(result);
    }

    @Test
    public void confirmedOrder_canConfirmUse_transitionsToUsed() {
        Order order = new Order();
        order.setStatus(OrderStatus.CONFIRMED);

        boolean result = OrderStateMachine.transition(order, Action.CONFIRM_USE);

        assertTrue(result);
        assertEquals(OrderStatus.USED, order.getStatus());
    }

    @Test
    public void canTransition_pendingPay_returnsTrue() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        assertTrue(OrderStateMachine.canTransition(order, Action.PAY));
    }

    @Test
    public void canTransition_confirmedPay_returnsFalse() {
        Order order = new Order();
        order.setStatus(OrderStatus.CONFIRMED);
        assertFalse(OrderStateMachine.canTransition(order, Action.PAY));
    }

    @Test
    public void canTransition_pendingCancel_returnsTrue() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        assertTrue(OrderStateMachine.canTransition(order, Action.CANCEL));
    }

    @Test
    public void canTransition_confirmedConfirmUse_returnsTrue() {
        Order order = new Order();
        order.setStatus(OrderStatus.CONFIRMED);
        assertTrue(OrderStateMachine.canTransition(order, Action.CONFIRM_USE));
    }

    @Test
    public void canTransition_usedConfirmUse_returnsFalse() {
        Order order = new Order();
        order.setStatus(OrderStatus.USED);
        assertFalse(OrderStateMachine.canTransition(order, Action.CONFIRM_USE));
    }

    @Test
    public void getTargetStatus_pay_returnsConfirmed() {
        assertEquals(OrderStatus.CONFIRMED,
                OrderStateMachine.getTargetStatus(OrderStatus.PENDING, Action.PAY));
    }

    @Test
    public void getTargetStatus_cancel_returnsCancelled() {
        assertEquals(OrderStatus.CANCELLED,
                OrderStateMachine.getTargetStatus(OrderStatus.PENDING, Action.CANCEL));
    }

    @Test
    public void getTargetStatus_requestRefund_returnsRefunding() {
        assertEquals(OrderStatus.REFUNDING,
                OrderStateMachine.getTargetStatus(OrderStatus.CONFIRMED, Action.REQUEST_REFUND));
    }

    @Test
    public void getTargetStatus_approveRefund_returnsRefunded() {
        assertEquals(OrderStatus.REFUNDED,
                OrderStateMachine.getTargetStatus(OrderStatus.REFUNDING, Action.APPROVE_REFUND));
    }

    @Test
    public void getTargetStatus_confirmUse_returnsUsed() {
        assertEquals(OrderStatus.USED,
                OrderStateMachine.getTargetStatus(OrderStatus.CONFIRMED, Action.CONFIRM_USE));
    }

    @Test
    public void allOrderStatusesAreCovered() {
        // Ensure every status in the enum has a displayName
        for (OrderStatus status : OrderStatus.values()) {
            assertNotNull("Display name should not be null for " + status.name(),
                    status.getDisplayName());
            assertFalse("Display name should not be empty for " + status.name(),
                    status.getDisplayName().isEmpty());
        }
    }
}
