package com.example.sportsvenuebooking.repository;

import com.example.sportsvenuebooking.model.User;

import java.util.List;

public class UserRepository {

    private final LocalJsonDataSource dataSource;

    public UserRepository(LocalJsonDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public interface UserCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public interface RegisterCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public void authenticate(String account, String password, AuthCallback callback) {
        dataSource.simulateDelay(() -> {
            List<User> users = dataSource.getUsers();
            for (User user : users) {
                if (user != null && account.equals(user.getPhone()) && password.equals(user.getPassword())) {
                    callback.onSuccess(user);
                    return;
                }
            }
            callback.onError("账号或密码错误");
        });
    }

    public void register(String name, String phone, String password, RegisterCallback callback) {
        dataSource.simulateDelay(() -> {
            if (name == null || name.trim().isEmpty()) {
                callback.onError("请输入昵称");
                return;
            }
            if (phone == null || phone.trim().isEmpty()) {
                callback.onError("请输入手机号");
                return;
            }
            if (password == null || password.trim().length() < 6) {
                callback.onError("密码至少 6 位");
                return;
            }
            if (dataSource.isPhoneRegistered(phone.trim())) {
                callback.onError("该手机号已注册");
                return;
            }

            User user = dataSource.addUser(name.trim(), phone.trim(), password.trim());
            if (user == null) {
                callback.onError("注册失败");
                return;
            }
            callback.onSuccess(user);
        });
    }

    public void getUserById(String userId, UserCallback callback) {
        dataSource.simulateDelay(() -> {
            List<User> users = dataSource.getUsers();
            for (User user : users) {
                if (user != null && userId.equals(user.getId())) {
                    callback.onSuccess(user);
                    return;
                }
            }
            callback.onError("用户不存在");
        });
    }

    public List<User> getAllUsers() {
        return dataSource.getUsers();
    }
}
