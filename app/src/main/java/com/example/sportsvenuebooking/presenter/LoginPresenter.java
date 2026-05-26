package com.example.sportsvenuebooking.presenter;

import com.example.sportsvenuebooking.contract.LoginContract;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.repository.UserRepository;

public class LoginPresenter extends BasePresenter<LoginContract.View> implements LoginContract.Presenter {

    private final UserRepository userRepo;
    private final SessionManager sessionManager;

    public LoginPresenter(UserRepository userRepo, SessionManager sessionManager) {
        this.userRepo = userRepo;
        this.sessionManager = sessionManager;
    }

    @Override
    public void login(String account, String password, boolean remember) {
        if (account == null || account.isEmpty()) {
            if (isViewAttached()) view.onLoginError("请输入账号");
            return;
        }
        if (password == null || password.isEmpty()) {
            if (isViewAttached()) view.onLoginError("请输入密码");
            return;
        }

        userRepo.authenticate(account, password, new UserRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                sessionManager.saveUser(user);
                if (remember) {
                    sessionManager.saveRememberPassword(account, password);
                    sessionManager.setAutoLogin(true);
                } else {
                    sessionManager.setAutoLogin(false);
                }
                if (isViewAttached()) view.onLoginSuccess(user);
            }

            @Override
            public void onError(String message) {
                if (isViewAttached()) view.onLoginError(message);
            }
        });
    }

    @Override
    public void register(String name, String phone, String password) {
        userRepo.register(name, phone, password, new UserRepository.RegisterCallback() {
            @Override
            public void onSuccess(User user) {
                sessionManager.saveUser(user);
                if (isViewAttached()) view.onLoginSuccess(user);
            }

            @Override
            public void onError(String message) {
                if (isViewAttached()) view.onLoginError(message);
            }
        });
    }

    @Override
    public void checkAutoLogin() {
        if (sessionManager.isLoggedIn()) {
            User user = sessionManager.getCurrentUser();
            if (isViewAttached() && user != null) {
                view.onLoginSuccess(user);
            }
            return;
        }

        if (sessionManager.isAutoLogin() && sessionManager.isRememberPassword()) {
            String account = sessionManager.getSavedAccount();
            String password = sessionManager.getSavedPassword();
            if (isViewAttached()) {
                view.fillSavedCredentials(account, password, true);
            }
        }
    }
}
