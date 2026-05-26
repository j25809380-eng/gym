package com.example.sportsvenuebooking.presenter;

import com.example.sportsvenuebooking.contract.ProfileContract;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.User;

public class ProfilePresenter extends BasePresenter<ProfileContract.View>
        implements ProfileContract.Presenter {

    private final SessionManager sessionManager;

    public ProfilePresenter(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void loadUserInfo() {
        User user = sessionManager.getCurrentUser();
        if (user == null) {
            if (isViewAttached()) {
                view.showToast("请先登录");
                view.onLogout();
            }
            return;
        }
        if (isViewAttached()) {
            view.showUserInfo(user);
        }
    }

    @Override
    public void logout() {
        sessionManager.clearAll();
        if (isViewAttached()) {
            view.showToast("已退出登录");
            view.onLogout();
        }
    }
}
