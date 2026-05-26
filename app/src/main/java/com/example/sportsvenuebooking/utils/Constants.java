package com.example.sportsvenuebooking.utils;

public class Constants {
    public static final String SP_NAME = "sports_venue_prefs";
    public static final String KEY_USER_JSON = "current_user_json";
    public static final String KEY_CACHED_USERS_JSON = "cached_users_json";
    public static final String KEY_ORDERS_JSON = "orders_json";
    public static final String KEY_REVIEWS_JSON = "reviews_json";
    public static final String KEY_CLAIMED_COUPONS_JSON = "claimed_coupons_json";
    public static final String KEY_REMEMBER_PWD = "remember_password";
    public static final String KEY_AUTO_LOGIN = "auto_login";
    public static final String KEY_SAVED_ACCOUNT = "saved_account";
    public static final String KEY_SAVED_PASSWORD = "saved_password";

    public static final String[] TIME_SLOTS = {
        "08:00-09:30", "09:30-11:00", "11:00-12:30",
        "14:00-15:30", "15:30-17:00", "18:00-19:30"
    };
    public static final String[] START_TIMES = {
        "08:00", "09:30", "11:00", "14:00", "15:30", "18:00"
    };
    public static final String[] END_TIMES = {
        "09:30", "11:00", "12:30", "15:30", "17:00", "19:30"
    };
}
