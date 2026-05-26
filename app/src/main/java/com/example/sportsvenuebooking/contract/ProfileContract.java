package com.example.sportsvenuebooking.contract;

import com.example.sportsvenuebooking.model.User;

public interface ProfileContract {

    interface View extends BaseView {
        void showUserInfo(User user);
        void onLogout();
    }

    interface Presenter {
        void attachView(View view);
        void detachView();
        void loadUserInfo();
        void logout();
    }
}
