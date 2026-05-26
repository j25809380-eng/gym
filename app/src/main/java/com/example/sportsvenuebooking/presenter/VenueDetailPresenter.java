package com.example.sportsvenuebooking.presenter;

import com.example.sportsvenuebooking.contract.VenueDetailContract;
import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.repository.SessionRepository;
import com.example.sportsvenuebooking.repository.VenueRepository;
import com.example.sportsvenuebooking.utils.DateUtils;

import java.util.List;

public class VenueDetailPresenter extends BasePresenter<VenueDetailContract.View>
        implements VenueDetailContract.Presenter {

    private final VenueRepository venueRepo;
    private final SessionRepository sessionRepo;
    private String venueId;
    private Venue currentVenue;
    private String selectedDate;
    private Session selectedSession;

    public VenueDetailPresenter(VenueRepository vr, SessionRepository sr) {
        this.venueRepo = vr;
        this.sessionRepo = sr;
    }

    @Override
    public void loadVenueDetail(String venueId) {
        this.venueId = venueId;
        if (!isViewAttached()) return;
        view.showLoading();
        venueRepo.getVenueById(venueId, new VenueRepository.VenueCallback() {
            @Override
            public void onSuccess(Venue venue) {
                currentVenue = venue;
                if (isViewAttached()) {
                    view.showVenueDetail(venue);
                    view.hideLoading();

                    // Generate 7 dates and select the first one by default
                    List<String> dates = DateUtils.getNext7Days();
                    selectedDate = dates.get(0);
                    view.showDates(dates);

                    // Load sessions for the first date
                    loadSessions(venueId, selectedDate);
                }
            }

            @Override
            public void onError(String message) {
                if (isViewAttached()) {
                    view.hideLoading();
                    view.showToast(message);
                }
            }
        });
    }

    @Override
    public void loadSessions(String venueId, String date) {
        if (!isViewAttached()) return;
        view.showLoading();
        sessionRepo.getSessionsByVenueAndDate(venueId, date, sessions -> {
            if (isViewAttached()) {
                view.hideLoading();
                view.showSessions(sessions);
            }
        });
    }

    @Override
    public void onDateSelected(String date) {
        this.selectedDate = date;
        this.selectedSession = null;
        loadSessions(venueId, date);
    }

    @Override
    public void onSessionSelected(Session session) {
        this.selectedSession = session;
        // The View observes the selected session via getSelectedSession()
    }

    /**
     * Expose the currently selected date for the View to use when navigating to BookingActivity.
     */
    public String getSelectedDate() {
        return selectedDate;
    }

    /**
     * Expose the currently selected session for the View to use when navigating to BookingActivity.
     */
    public Session getSelectedSession() {
        return selectedSession;
    }

    /**
     * Expose the current venue for the View to use when navigating to BookingActivity.
     */
    public Venue getCurrentVenue() {
        return currentVenue;
    }
}
