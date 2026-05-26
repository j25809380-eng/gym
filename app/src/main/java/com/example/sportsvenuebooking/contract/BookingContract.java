package com.example.sportsvenuebooking.contract;

import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.Venue;

public interface BookingContract {

    interface View extends BaseView {
        void showBookingConfirm(Venue venue, Session session);
        void showBookingError(String message);
        void showPaymentDialog(double amount);
        void onPaymentSuccess(String orderId);
        void onPaymentError(String message);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();
        void setBookingInfo(String venueId, String sessionId);
        void confirmBooking();
        void pay(String method);
        void checkConflict();
    }
}

