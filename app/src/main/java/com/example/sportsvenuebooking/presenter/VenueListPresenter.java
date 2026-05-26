package com.example.sportsvenuebooking.presenter;

import com.example.sportsvenuebooking.contract.VenueListContract;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.repository.VenueRepository;

import java.util.ArrayList;
import java.util.List;

public class VenueListPresenter extends BasePresenter<VenueListContract.View>
        implements VenueListContract.Presenter {

    private final VenueRepository venueRepo;
    private final List<Venue> allVenues;

    public VenueListPresenter(VenueRepository vr) {
        this.venueRepo = vr;
        this.allVenues = new ArrayList<>();
    }

    @Override
    public void loadVenues() {
        if (!isViewAttached()) return;
        view.showLoading();
        venueRepo.getAllVenues(venues -> {
            allVenues.clear();
            allVenues.addAll(venues);
            if (isViewAttached()) {
                view.hideLoading();
                view.showVenues(venues);
            }
        });
    }

    @Override
    public void filterByType(VenueType type) {
        if (!isViewAttached()) return;
        if (type == null) {
            // "全部" — show all cached venues
            view.showVenues(new ArrayList<>(allVenues));
            return;
        }
        List<Venue> filtered = new ArrayList<>();
        for (Venue venue : allVenues) {
            if (venue.getType() == type) {
                filtered.add(venue);
            }
        }
        view.showVenues(filtered);
    }

    @Override
    public void search(String keyword) {
        if (!isViewAttached()) return;
        if (keyword == null || keyword.trim().isEmpty()) {
            // Empty keyword — show all cached venues
            if (!allVenues.isEmpty()) {
                view.showVenues(new ArrayList<>(allVenues));
            } else {
                loadVenues();
            }
            return;
        }
        view.showLoading();
        venueRepo.searchVenues(keyword.trim(), results -> {
            if (isViewAttached()) {
                view.hideLoading();
                view.showVenues(results);
            }
        });
    }

    @Override
    public void onVenueClick(Venue venue) {
        // No-op: navigation is handled by the adapter click listener → Activity
    }
}
