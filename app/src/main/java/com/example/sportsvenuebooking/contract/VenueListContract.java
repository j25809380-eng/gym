package com.example.sportsvenuebooking.contract;

import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;

import java.util.List;

public interface VenueListContract {

    interface View extends BaseView {
        void showVenues(List<Venue> venues);
        void showError(String message);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();
        void loadVenues();
        void filterByType(VenueType type);
        void search(String keyword);
        void onVenueClick(Venue venue);
    }
}
