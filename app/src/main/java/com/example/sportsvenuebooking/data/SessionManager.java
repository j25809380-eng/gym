package com.example.sportsvenuebooking.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Base64;

import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.utils.Constants;
import com.google.gson.Gson;

import java.nio.charset.StandardCharsets;

public class SessionManager {

    private final SharedPreferences sp;
    private final Gson gson;

    public SessionManager(Context context) {
        this.sp = context.getSharedPreferences(Constants.SP_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    // ===================== User Session =====================

    public void saveUser(User user) {
        // Strip password before persisting — never store plaintext passwords
        if (user != null) {
            user.setPassword(null);
        }
        String json = gson.toJson(user);
        sp.edit().putString(Constants.KEY_USER_JSON, json).apply();
    }

    public User getCurrentUser() {
        String json = sp.getString(Constants.KEY_USER_JSON, null);
        if (TextUtils.isEmpty(json)) return null;
        try {
            return gson.fromJson(json, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    public void clearUser() {
        sp.edit().remove(Constants.KEY_USER_JSON).apply();
    }

    public boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    // ===================== Remember Password =====================
    // NOTE: Demo-only simple encoding. A production app must use
    // EncryptedSharedPreferences or Android Keystore for credentials.

    public void saveRememberPassword(String account, String password) {
        sp.edit()
                .putString(Constants.KEY_SAVED_ACCOUNT, account)
                .putString(Constants.KEY_SAVED_PASSWORD, encode(password))
                .putBoolean(Constants.KEY_REMEMBER_PWD, true)
                .apply();
    }

    public String getSavedAccount() {
        return sp.getString(Constants.KEY_SAVED_ACCOUNT, "");
    }

    public String getSavedPassword() {
        String encoded = sp.getString(Constants.KEY_SAVED_PASSWORD, "");
        return encoded.isEmpty() ? "" : decode(encoded);
    }

    public boolean isRememberPassword() {
        return sp.getBoolean(Constants.KEY_REMEMBER_PWD, false);
    }

    private String encode(String value) {
        return Base64.encodeToString(value.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
    }

    private String decode(String value) {
        try {
            return new String(Base64.decode(value, Base64.NO_WRAP), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    // ===================== Auto Login =====================

    public void setAutoLogin(boolean autoLogin) {
        sp.edit().putBoolean(Constants.KEY_AUTO_LOGIN, autoLogin).apply();
    }

    public boolean isAutoLogin() {
        return sp.getBoolean(Constants.KEY_AUTO_LOGIN, false);
    }

    // ===================== Orders Persistence =====================

    public void saveOrdersJson(String json) {
        sp.edit().putString(Constants.KEY_ORDERS_JSON, json).apply();
    }

    public String getOrdersJson() {
        return sp.getString(Constants.KEY_ORDERS_JSON, "[]");
    }

    // ===================== Reviews Persistence =====================

    public void saveReviewsJson(String json) {
        sp.edit().putString(Constants.KEY_REVIEWS_JSON, json).apply();
    }

    public String getReviewsJson() {
        return sp.getString(Constants.KEY_REVIEWS_JSON, "[]");
    }

    // ===================== Coupons Persistence =====================

    public void saveClaimedCouponsJson(String json) {
        sp.edit().putString(Constants.KEY_CLAIMED_COUPONS_JSON, json).apply();
    }

    public String getClaimedCouponsJson() {
        return sp.getString(Constants.KEY_CLAIMED_COUPONS_JSON, "[]");
    }

    // ===================== Clear All =====================

    public void clearAll() {
        sp.edit().clear().apply();
    }
}
