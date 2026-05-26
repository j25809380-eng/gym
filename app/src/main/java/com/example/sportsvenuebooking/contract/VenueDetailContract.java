package com.example.sportsvenuebooking.contract;

import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.Venue;

import java.util.List;

public interface VenueDetailContract {

    interface View extends BaseView {
        void showVenueDetail(Venue venue);
        void showSessions(List<Session> sessions);
        void showDates(List<String> dates);
        void onBookingSuccess(String orderId);
        void showBookingError(String message);
    }

    interface Presenter {
        void loadVenueDetail(String venueId);
        void loadSessions(String venueId, String date);
        void onDateSelected(String date);
        void onSessionSelected(Session session);
    }
}
