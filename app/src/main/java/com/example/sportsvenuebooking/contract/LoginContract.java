package com.example.sportsvenuebooking.contract;

import com.example.sportsvenuebooking.model.User;

public interface LoginContract {

    interface View extends BaseView {
        void onLoginSuccess(User user);
        void onLoginError(String message);
        void fillSavedCredentials(String account, String password, boolean remember);
    }

    interface Presenter {
        void attachView(View view);
        void detachView();
        void login(String account, String password, boolean remember);
        void register(String name, String phone, String password);
        void checkAutoLogin();
    }
}
