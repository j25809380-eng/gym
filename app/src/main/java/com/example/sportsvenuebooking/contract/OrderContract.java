package com.example.sportsvenuebooking.contract;

import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;

import java.util.List;

public interface OrderContract {

    interface View extends BaseView {
        void showOrders(List<Order> orders);
        void onActionSuccess(String message);
        void onActionError(String message);
        void onOrderMovedToStatus(OrderStatus status, String message);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();
        void loadOrders(String userId);
        void filterByStatus(OrderStatus status);
        void payOrder(String orderId);
        void cancelOrder(String orderId);
        void requestRefund(String orderId);
        void confirmUse(String orderId);
    }
}
