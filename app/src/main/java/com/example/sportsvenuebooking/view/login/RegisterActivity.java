package com.example.sportsvenuebooking.view.login;

import android.content.Intent;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.contract.LoginContract;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.model.UserRole;
import com.example.sportsvenuebooking.presenter.LoginPresenter;
import com.example.sportsvenuebooking.repository.UserRepository;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.home.HomeActivity;
import com.example.sportsvenuebooking.view.admin.AdminVenueActivity;
import com.example.sportsvenuebooking.view.admin.SuperAdminActivity;

public class RegisterActivity extends BaseActivity<LoginContract.Presenter> implements LoginContract.View {

    private EditText etName;
    private EditText etPhone;
    private EditText etPassword;
    private EditText etConfirm;
    private Button btnRegister;

    @Override
    protected LoginContract.Presenter createPresenter() {
        UserRepository userRepo = new UserRepository(AppApplication.getInstance().getDataSource());
        SessionManager sessionManager = AppApplication.getInstance().getSessionManager();
        LoginPresenter presenter = new LoginPresenter(userRepo, sessionManager);
        presenter.attachView(this);
        return presenter;
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_register;
    }

    @Override
    protected void initViews() {
        etName = findViewById(R.id.et_register_name);
        etPhone = findViewById(R.id.et_register_phone);
        etPassword = findViewById(R.id.et_register_password);
        etConfirm = findViewById(R.id.et_register_confirm);
        btnRegister = findViewById(R.id.btn_register);
        TextView tvBackToLogin = findViewById(R.id.tv_back_to_login);

        btnRegister.setOnClickListener(v -> submitRegister());

        etConfirm.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            boolean isDone = actionId == EditorInfo.IME_ACTION_DONE;
            boolean isEnter = event != null
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER;
            if (isDone || isEnter) {
                submitRegister();
                return true;
            }
            return false;
        });

        if (tvBackToLogin != null) {
            tvBackToLogin.setOnClickListener(v -> finish());
        }
    }

    @Override
    protected void initData() {
    }

    private void submitRegister() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        if (name.isEmpty()) {
            showToast("请输入昵称");
            return;
        }
        if (phone.isEmpty()) {
            showToast("请输入手机号");
            return;
        }
        if (password.length() < 6) {
            showToast("密码至少 6 位");
            return;
        }
        if (!password.equals(confirm)) {
            showToast("两次密码不一致");
            return;
        }

        showLoading();
        presenter.register(name, phone, password);
    }

    @Override
    public void onLoginSuccess(User user) {
        hideLoading();
        Intent intent;
        if (user.getRole() == UserRole.VENUE_ADMIN) {
            intent = new Intent(this, AdminVenueActivity.class);
        } else if (user.getRole() == UserRole.SUPER_ADMIN) {
            intent = new Intent(this, SuperAdminActivity.class);
        } else {
            intent = new Intent(this, HomeActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onLoginError(String message) {
        hideLoading();
        showToast(message);
    }

    @Override
    public void fillSavedCredentials(String account, String password, boolean remember) {
        // no-op for register page
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
    }
}
