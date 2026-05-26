package com.example.sportsvenuebooking.repository;

import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;

import java.util.ArrayList;
import java.util.List;

public class VenueRepository {

    private final LocalJsonDataSource dataSource;

    public VenueRepository(LocalJsonDataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ===================== Inner Interfaces =====================

    public interface VenueListCallback {
        void onSuccess(List<Venue> venues);
    }

    public interface VenueCallback {
        void onSuccess(Venue venue);
        void onError(String message);
    }

    // ===================== Methods =====================

    /**
     * Get all venues.
     */
    public void getAllVenues(VenueListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Venue> venues = dataSource.getVenues();
            callback.onSuccess(venues);
        });
    }

    /**
     * Filter venues by type.
     */
    public void getVenuesByType(VenueType type, VenueListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Venue> venues = dataSource.getVenues();
            List<Venue> filtered = new ArrayList<>();
            for (Venue venue : venues) {
                if (venue.getType() == type) {
                    filtered.add(venue);
                }
            }
            callback.onSuccess(filtered);
        });
    }

    /**
     * Search venues by keyword (name or address contains).
     */
    public void searchVenues(String keyword, VenueListCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Venue> venues = dataSource.getVenues();
            List<Venue> results = new ArrayList<>();
            String lowerKeyword = keyword.toLowerCase();
            for (Venue venue : venues) {
                if (venue.getName().toLowerCase().contains(lowerKeyword)
                        || venue.getAddress().toLowerCase().contains(lowerKeyword)) {
                    results.add(venue);
                }
            }
            callback.onSuccess(results);
        });
    }

    /**
     * Get venue by ID.
     */
    public void getVenueById(String id, VenueCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Venue> venues = dataSource.getVenues();
            for (Venue venue : venues) {
                if (venue.getId().equals(id)) {
                    callback.onSuccess(venue);
                    return;
                }
            }
            callback.onError("场馆不存在");
        });
    }
}
