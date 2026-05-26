package com.example.sportsvenuebooking.utils;

import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;

public class OrderStateMachine {

    public enum Action {
        PAY,
        CANCEL,
        REQUEST_REFUND,
        APPROVE_REFUND,
        CONFIRM_USE
    }

    /**
     * Check whether the given action is allowed on the order in its current state.
     *
     * @param order  the order to check
     * @param action the action to validate
     * @return true if the transition is allowed
     */
    public static boolean canTransition(Order order, Action action) {
        OrderStatus status = order.getStatus();

        switch (action) {
            case PAY:
                // PAY is allowed only when order is PENDING
                return status == OrderStatus.PENDING;

            case CANCEL:
                // CANCEL is allowed when order is still pending or already confirmed
                return status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED;

            case REQUEST_REFUND:
                // REQUEST_REFUND is allowed when order is CONFIRMED and the session
                // has not yet started (is not before now)
                return status == OrderStatus.CONFIRMED
                        && !DateUtils.isBeforeNow(order.getDate(), order.getStartTime());

            case APPROVE_REFUND:
                // APPROVE_REFUND is allowed only when order is REFUNDING
                return status == OrderStatus.REFUNDING;

            case CONFIRM_USE:
                // CONFIRM_USE is allowed only when order is CONFIRMED
                return status == OrderStatus.CONFIRMED;

            default:
                return false;
        }
    }

    /**
     * Get the target status for a given action, regardless of current state.
     *
     * @param currentStatus the current status of the order
     * @param action        the action to map
     * @return the target OrderStatus after the action
     */
    public static OrderStatus getTargetStatus(OrderStatus currentStatus, Action action) {
        switch (action) {
            case PAY:
                return OrderStatus.CONFIRMED;
            case CANCEL:
                return OrderStatus.CANCELLED;
            case REQUEST_REFUND:
                return OrderStatus.REFUNDING;
            case APPROVE_REFUND:
                return OrderStatus.REFUNDED;
            case CONFIRM_USE:
                return OrderStatus.USED;
            default:
                return currentStatus;
        }
    }

    /**
     * Execute a state transition on the order. If the action is valid, the order's
     * status will be updated. For PAY actions, the payTime is also set.
     *
     * @param order  the order to transition
     * @param action the action to execute
     * @return true if the transition was successful, false if not allowed
     */
    public static boolean transition(Order order, Action action) {
        if (!canTransition(order, action)) {
            return false;
        }

        OrderStatus targetStatus = getTargetStatus(order.getStatus(), action);
        order.setStatus(targetStatus);

        if (action == Action.PAY) {
            order.setPayTime(DateUtils.getNow());
        }

        return true;
    }
}
