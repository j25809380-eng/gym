package com.example.sportsvenuebooking.presenter;

import android.os.Handler;
import android.os.Looper;

import com.example.sportsvenuebooking.contract.OrderContract;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.repository.OrderRepository;
import com.example.sportsvenuebooking.repository.SessionRepository;
import com.example.sportsvenuebooking.utils.OrderStateMachine;

import java.util.ArrayList;
import java.util.List;

public class OrderPresenter extends BasePresenter<OrderContract.View>
        implements OrderContract.Presenter {

    private final OrderRepository orderRepo;
    private final SessionRepository sessionRepo;
    private final SessionManager sessionManager;

    private String userId;
    private List<Order> allUserOrders;
    private OrderStatus currentFilter;

    public OrderPresenter(OrderRepository orderRepo, SessionRepository sessionRepo,
                          SessionManager sessionManager) {
        this.orderRepo = orderRepo;
        this.sessionRepo = sessionRepo;
        this.sessionManager = sessionManager;
        this.allUserOrders = new ArrayList<>();
        this.currentFilter = null;
        this.userId = null;
    }

    @Override
    public void loadOrders(String userId) {
        this.userId = userId;
        if (isViewAttached()) {
            view.showLoading();
        }
        orderRepo.getUserOrders(userId, new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                allUserOrders = orders;
                applyFilter();
                if (isViewAttached()) {
                    view.hideLoading();
                }
            }
        });
    }

    @Override
    public void filterByStatus(OrderStatus status) {
        currentFilter = status;
        applyFilter();
    }

    private void applyFilter() {
        List<Order> filtered;
        if (currentFilter == null) {
            filtered = new ArrayList<>(allUserOrders);
        } else {
            filtered = new ArrayList<>();
            for (Order order : allUserOrders) {
                if (order.getStatus() == currentFilter) {
                    filtered.add(order);
                }
            }
        }
        if (isViewAttached()) {
            view.showOrders(filtered);
        }
    }

    @Override
    public void payOrder(String orderId) {
        Order order = findOrder(orderId);
        if (order == null) {
            if (isViewAttached()) view.onActionError("订单不存在");
            return;
        }

        boolean success = OrderStateMachine.transition(order, OrderStateMachine.Action.PAY);
        if (!success) {
            if (isViewAttached()) view.onActionError("当前订单状态不允许支付");
            return;
        }

        orderRepo.updateOrderStatus(order.getId(), OrderStatus.CONFIRMED);
        sessionRepo.bookSession(order.getSessionId());
        reloadAndNotify("支付成功");
    }

    @Override
    public void cancelOrder(String orderId) {
        Order order = findOrder(orderId);
        if (order == null) {
            if (isViewAttached()) view.onActionError("订单不存在");
            return;
        }

        boolean success = OrderStateMachine.transition(order, OrderStateMachine.Action.CANCEL);
        if (!success) {
            if (isViewAttached()) view.onActionError("当前订单状态不允许取消");
            return;
        }

        orderRepo.updateOrderStatus(order.getId(), OrderStatus.CANCELLED);
        sessionRepo.releaseSession(order.getSessionId());
        reloadAndNotify("订单已取消");
    }

    @Override
    public void requestRefund(String orderId) {
        Order order = findOrder(orderId);
        if (order == null) {
            if (isViewAttached()) view.onActionError("订单不存在");
            return;
        }

        boolean success = OrderStateMachine.transition(order, OrderStateMachine.Action.REQUEST_REFUND);
        if (!success) {
            if (isViewAttached()) view.onActionError("当前订单状态不允许退款");
            return;
        }

        orderRepo.updateOrderStatus(order.getId(), OrderStatus.REFUNDING);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Order refreshedOrder = findOrder(orderId);
            if (refreshedOrder == null) return;

            boolean approveOk = OrderStateMachine.transition(refreshedOrder,
                    OrderStateMachine.Action.APPROVE_REFUND);
            if (approveOk) {
                orderRepo.updateOrderStatus(refreshedOrder.getId(), OrderStatus.REFUNDED);
                sessionRepo.releaseSession(refreshedOrder.getSessionId());
            }
            reloadAndNotify("退款成功");
        }, 1000);
    }

    @Override
    public void confirmUse(String orderId) {
        Order order = findOrder(orderId);
        if (order == null) {
            if (isViewAttached()) view.onActionError("订单不存在");
            return;
        }

        boolean success = OrderStateMachine.transition(order, OrderStateMachine.Action.CONFIRM_USE);
        if (!success) {
            if (isViewAttached()) view.onActionError("当前订单状态不允许确认使用");
            return;
        }

        orderRepo.updateOrderStatus(order.getId(), OrderStatus.USED);
        reloadAndNotify(OrderStatus.USED, "确认使用成功");
    }

    private Order findOrder(String orderId) {
        for (Order order : allUserOrders) {
            if (order.getId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }

    private void reloadAndNotify(String message) {
        reloadAndNotify(null, message);
    }

    private void reloadAndNotify(OrderStatus movedToStatus, String message) {
        if (userId == null) return;
        orderRepo.getUserOrders(userId, new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                allUserOrders = orders;
                applyFilter();
                if (isViewAttached()) {
                    if (movedToStatus != null) {
                        view.onOrderMovedToStatus(movedToStatus, message);
                    }
                    view.onActionSuccess(message);
                }
            }
        });
    }
}
