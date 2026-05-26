package com.example.sportsvenuebooking.repository;

import com.example.sportsvenuebooking.model.Session;

import java.util.ArrayList;
import java.util.List;

public class SessionRepository {

    private final LocalJsonDataSource dataSource;

    public SessionRepository(LocalJsonDataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ===================== Inner Interfaces =====================

    public interface SessionCallback {
        void onSuccess(List<Session> sessions);
    }

    public interface SingleSessionCallback {
        void onSuccess(Session session);
        void onError(String message);
    }

    // ===================== Methods =====================

    /**
     * Get sessions filtered by venueId and date.
     */
    public void getSessionsByVenueAndDate(String venueId, String date, SessionCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Session> sessions = dataSource.getSessions();
            List<Session> filtered = new ArrayList<>();
            for (Session session : sessions) {
                if (session.getVenueId().equals(venueId) && session.getDate().equals(date)) {
                    filtered.add(session);
                }
            }
            callback.onSuccess(filtered);
        });
    }

    /**
     * Get a single session by its ID.
     */
    public void getSessionById(String id, SingleSessionCallback callback) {
        dataSource.simulateDelay(() -> {
            List<Session> sessions = dataSource.getSessions();
            for (Session session : sessions) {
                if (session.getId().equals(id)) {
                    callback.onSuccess(session);
                    return;
                }
            }
            callback.onError("场次不存在");
        });
    }

    /**
     * Book a session: increment bookedCount if not full.
     * @return true if booking succeeded, false if session is full or not found.
     */
    public boolean bookSession(String sessionId) {
        List<Session> sessions = dataSource.getSessions();
        for (Session session : sessions) {
            if (session.getId().equals(sessionId)) {
                if (!session.isAvailable()) {
                    return false;
                }
                session.setBookedCount(session.getBookedCount() + 1);
                if (session.isFull()) {
                    session.setStatus("FULL");
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Release a session: decrement bookedCount if currently > 0.
     */
    public void releaseSession(String sessionId) {
        List<Session> sessions = dataSource.getSessions();
        for (Session session : sessions) {
            if (session.getId().equals(sessionId)) {
                if (session.getBookedCount() > 0) {
                    session.setBookedCount(session.getBookedCount() - 1);
                    if (!session.isFull() && "FULL".equals(session.getStatus())) {
                        session.setStatus("AVAILABLE");
                    }
                }
                return;
            }
        }
    }
}
