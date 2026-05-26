package com.example.sportsvenuebooking.view.login;

import android.content.Intent;
import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.View;
import android.widget.TextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;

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

public class LoginActivity extends BaseActivity<LoginContract.Presenter> implements LoginContract.View {

    private EditText etAccount;
    private EditText etPassword;
    private CheckBox cbRemember;
    private CheckBox cbAuto;
    private Button btnLogin;
    private TextView tvGoRegister;
    private View heroPanel;
    private View highlightCard;
    private View loginFormCard;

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
        return R.layout.activity_login;
    }

    @Override
    protected void initViews() {
        etAccount = findViewById(R.id.et_account);
        etPassword = findViewById(R.id.et_password);
        cbRemember = findViewById(R.id.cb_remember);
        cbAuto = findViewById(R.id.cb_auto);
        btnLogin = findViewById(R.id.btn_login);
        tvGoRegister = findViewById(R.id.tv_go_register);
        heroPanel = findViewById(R.id.hero_panel);
        highlightCard = findViewById(R.id.cv_highlight);
        loginFormCard = findViewById(R.id.cv_login_form);

        cbAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && !cbRemember.isChecked()) {
                cbRemember.setChecked(true);
            }
        });

        etPassword.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            boolean isDone = actionId == EditorInfo.IME_ACTION_DONE;
            boolean isEnter = event != null
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER;
            if (isDone || isEnter) {
                btnLogin.performClick();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> {
            String account = etAccount.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (account.isEmpty()) {
                showToast("请输入账号");
                return;
            }
            if (password.isEmpty()) {
                showToast("请输入密码");
                return;
            }

            showLoading();
            presenter.login(account, password, cbRemember.isChecked());
        });

        if (tvGoRegister != null) {
            tvGoRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        }

        playEntranceMotion();
    }

    @Override
    protected void initData() {
        presenter.checkAutoLogin();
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
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
    }

    @Override
    public void fillSavedCredentials(String account, String password, boolean remember) {
        etAccount.setText(account);
        etPassword.setText(password);
        cbRemember.setChecked(remember);
        cbAuto.setChecked(remember);
    }

    private void playEntranceMotion() {
        animateIn(heroPanel, 0);
        animateIn(highlightCard, 90);
        animateIn(loginFormCard, 150);
    }

    private void animateIn(View view, long delay) {
        if (view == null) {
            return;
        }
        view.setAlpha(0f);
        view.setTranslationY(dp(18));
        AnimatorSet animator = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.login_float_in);
        animator.setTarget(view);
        animator.setStartDelay(delay);
        animator.start();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
