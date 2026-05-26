package com.example.sportsvenuebooking;

import android.app.Application;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.repository.LocalJsonDataSource;

public class AppApplication extends Application {
    private static AppApplication instance;
    private LocalJsonDataSource dataSource;
    private SessionManager sessionManager;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        sessionManager = new SessionManager(this);
        dataSource = new LocalJsonDataSource(this);
    }

    public static AppApplication getInstance() {
        return instance;
    }

    public LocalJsonDataSource getDataSource() {
        return dataSource;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }
}
