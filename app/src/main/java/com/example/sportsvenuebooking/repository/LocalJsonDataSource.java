package com.example.sportsvenuebooking.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.Review;
import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.utils.Constants;
import com.example.sportsvenuebooking.utils.DateUtils;
import com.example.sportsvenuebooking.utils.JsonUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class LocalJsonDataSource {

    private final Context context;
    private final Handler mainHandler;
    private final Random random;
    private final Gson gson;

    private final List<User> cachedUsers;
    private final List<Venue> cachedVenues;
    private final List<Session> cachedSessions;
    private List<Order> cachedOrders;
    private List<Review> cachedReviews;
    private SessionManager sessionManager;

    public LocalJsonDataSource(Context context) {
        this.context = context.getApplicationContext();
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.random = new Random();
        this.gson = new Gson();

        String usersJson = JsonUtils.readRawJson(context, R.raw.users);
        this.cachedUsers = JsonUtils.parseList(usersJson, User.class);
        restoreUsersFromCache();

        String venuesJson = JsonUtils.readRawJson(context, R.raw.venues);
        this.cachedVenues = JsonUtils.parseList(venuesJson, Venue.class);
        normalizeVenueImages();

        String sessionsJson = JsonUtils.readRawJson(context, R.raw.sessions);
        this.cachedSessions = JsonUtils.parseList(sessionsJson, Session.class);
        ensureUpcomingSessions();

        this.cachedOrders = null;
        this.cachedReviews = null;
        this.sessionManager = new SessionManager(context);
    }

    /**
     * Keep the bundled demo sessions useful even when the static JSON is incomplete or stale.
     */
    private void ensureUpcomingSessions() {
        if (cachedSessions == null || cachedVenues == null) {
            return;
        }

        List<String> next7Days = DateUtils.getNext7Days();
        int index = cachedSessions.size() + 1;

        for (Venue venue : cachedVenues) {
            for (String date : next7Days) {
                if (hasAnySession(venue.getId(), date)) {
                    continue;
                }
                for (int i = 0; i < Constants.START_TIMES.length; i++) {
                    String id = "s" + String.format("%04d", index);
                    String startTime = Constants.START_TIMES[i];
                    String endTime = Constants.END_TIMES[i];
                    double price = calculatePrice(venue.getType(), i);
                    int totalCount = getVenueCapacity(venue.getType());
                    int bookedCount = random.nextInt(Math.min(4, totalCount));
                    String status = "AVAILABLE";

                    cachedSessions.add(new Session(id, venue.getId(), date,
                            startTime, endTime, price, totalCount, bookedCount, status));
                    index++;
                }
            }
        }
    }

    /**
     * Keep venue artwork stable from the bundled JSON first.
     * If a venue has no artwork configured, fall back to the sport type.
     */
    private void normalizeVenueImages() {
        if (cachedVenues == null) {
            return;
        }

        for (Venue venue : cachedVenues) {
            if (venue == null) {
                continue;
            }
            List<String> images = venue.getImages();
            if (images == null || images.isEmpty()) {
                images = buildVenueImages(venue.getName(), venue.getType());
                if (images != null && !images.isEmpty()) {
                    venue.setImages(images);
                }
            }
            normalizeVenueHours(venue);
        }
    }

    private void normalizeVenueHours(Venue venue) {
        if (venue == null) {
            return;
        }
        if (venue.getOpenTime() == null || venue.getOpenTime().trim().isEmpty()) {
            venue.setOpenTime("08:00");
        }
        if (venue.getCloseTime() == null || venue.getCloseTime().trim().isEmpty()) {
            venue.setCloseTime("22:00");
        }
    }

    private List<String> buildVenueImages(String venueName, VenueType type) {
        if (venueName != null) {
            if (venueName.contains("篮球")) {
                return buildImagePair("venue_basketball");
            } else if (venueName.contains("足球")) {
                return buildImagePair("venue_football");
            } else if (venueName.contains("羽毛球")) {
                return buildImagePair("venue_badminton");
            } else if (venueName.contains("游泳")) {
                return buildImagePair("venue_swimming");
            } else if (venueName.contains("网球")) {
                return buildImagePair("venue_tennis");
            } else if (venueName.contains("乒乓球")) {
                return buildImagePair("venue_table_tennis");
            } else if (venueName.contains("健身")) {
                return buildImagePair("venue_gym");
            } else if (venueName.contains("排球")) {
                return buildImagePair("venue_volleyball");
            } else if (venueName.contains("瑜伽")) {
                return buildImagePair("venue_yoga");
            } else if (venueName.contains("拳击")) {
                return buildImagePair("venue_boxing");
            } else if (venueName.contains("攀岩")) {
                return buildImagePair("venue_climbing");
            } else if (venueName.contains("壁球")) {
                return buildImagePair("venue_squash");
            } else if (venueName.contains("台球")) {
                return buildImagePair("venue_billiards");
            } else if (venueName.contains("滑冰")) {
                return buildImagePair("venue_skating");
            } else if (venueName.contains("射箭")) {
                return buildImagePair("venue_archery");
            }
        }

        switch (type) {
            case BASKETBALL:
                return buildImagePair("venue_basketball");
            case FOOTBALL:
                return buildImagePair("venue_football");
            case BADMINTON:
                return buildImagePair("venue_badminton");
            case SWIMMING:
                return buildImagePair("venue_swimming");
            case TENNIS:
                return buildImagePair("venue_tennis");
            case TABLE_TENNIS:
                return buildImagePair("venue_table_tennis");
            case GYM:
                return buildImagePair("venue_gym");
            case VOLLEYBALL:
                return buildImagePair("venue_volleyball");
            case YOGA:
                return buildImagePair("venue_yoga");
            case BOXING:
                return buildImagePair("venue_boxing");
            case CLIMBING:
                return buildImagePair("venue_climbing");
            case SQUASH:
                return buildImagePair("venue_squash");
            case BILLIARDS:
                return buildImagePair("venue_billiards");
            case SKATING:
                return buildImagePair("venue_skating");
            case ARCHERY:
                return buildImagePair("venue_archery");
            default:
                return null;
        }
    }

    private List<String> buildImagePair(String baseName) {
        List<String> images = new ArrayList<>(2);
        images.add(baseName);
        images.add(baseName + "_alt");
        return images;
    }

    private boolean hasAnySession(String venueId, String date) {
        for (Session session : cachedSessions) {
            if (venueId.equals(session.getVenueId()) && date.equals(session.getDate())) {
                return true;
            }
        }
        return false;
    }

    private double calculatePrice(VenueType type, int slotIndex) {
        int typeOrdinal = type != null ? type.ordinal() : 0;
        boolean isAfternoonOrEvening = slotIndex >= 3;
        return 30.0 + typeOrdinal * 4 + (isAfternoonOrEvening ? 15 : 0);
    }

    private int getVenueCapacity(VenueType type) {
        if (type == null) {
            return 4;
        }
        switch (type) {
            case FOOTBALL:
            case SWIMMING:
            case GYM:
            case SKATING:
                return 12;
            case YOGA:
            case BOXING:
            case ARCHERY:
                return 8;
            default:
                return 4;
        }
    }

    public void simulateDelay(Runnable callback) {
        int delay = 200 + random.nextInt(301);
        mainHandler.postDelayed(callback, delay);
    }

    public List<User> getUsers() {
        return cachedUsers;
    }

    public synchronized boolean isPhoneRegistered(String phone) {
        if (TextUtils.isEmpty(phone) || cachedUsers == null) {
            return false;
        }
        for (User user : cachedUsers) {
            if (user != null && phone.equals(user.getPhone())) {
                return true;
            }
        }
        return false;
    }

    public synchronized User addUser(String name, String phone, String password) {
        if (cachedUsers == null) {
            return null;
        }
        if (isPhoneRegistered(phone)) {
            return null;
        }

        User user = new User(
                "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 8),
                name,
                phone,
                password,
                com.example.sportsvenuebooking.model.UserRole.USER,
                null,
                ""
        );
        cachedUsers.add(user);
        persistUsers();
        return user;
    }

    private void restoreUsersFromCache() {
        try {
            String json = context.getSharedPreferences(Constants.SP_NAME, Context.MODE_PRIVATE)
                    .getString(Constants.KEY_CACHED_USERS_JSON, null);
            if (!TextUtils.isEmpty(json)) {
                Type listType = new TypeToken<List<User>>() {}.getType();
                List<User> stored = gson.fromJson(json, listType);
                if (stored != null && !stored.isEmpty()) {
                    cachedUsers.clear();
                    cachedUsers.addAll(stored);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void persistUsers() {
        try {
            String json = gson.toJson(cachedUsers);
            context.getSharedPreferences(Constants.SP_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(Constants.KEY_CACHED_USERS_JSON, json)
                    .apply();
        } catch (Exception ignored) {
        }
    }

    public List<Venue> getVenues() {
        return cachedVenues;
    }

    public List<Session> getSessions() {
        return cachedSessions;
    }

    public List<Order> getOrders() {
        if (cachedOrders == null) {
            String json = sessionManager.getOrdersJson();
            try {
                Type listType = new TypeToken<List<Order>>() {}.getType();
                cachedOrders = gson.fromJson(json, listType);
            } catch (Exception e) {
                cachedOrders = new ArrayList<>();
            }
        }
        return cachedOrders;
    }

    public void saveOrders(List<Order> orders) {
        this.cachedOrders = orders;
        String json = gson.toJson(orders);
        sessionManager.saveOrdersJson(json);
    }

    public List<Review> getReviews() {
        if (cachedReviews == null) {
            String json = sessionManager.getReviewsJson();
            try {
                Type listType = new TypeToken<List<Review>>() {}.getType();
                cachedReviews = gson.fromJson(json, listType);
            } catch (Exception e) {
                cachedReviews = new ArrayList<>();
            }
        }
        return cachedReviews;
    }

    public void saveReviews(List<Review> reviews) {
        this.cachedReviews = reviews;
        String json = gson.toJson(reviews);
        sessionManager.saveReviewsJson(json);
    }
}
