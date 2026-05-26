package com.example.sportsvenuebooking.view.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.contract.ProfileContract;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.presenter.ProfilePresenter;
import com.example.sportsvenuebooking.view.SwipeBackToHomeActivity;
import com.example.sportsvenuebooking.view.service.ServiceCenterActivity;
import com.example.sportsvenuebooking.view.order.OrderListActivity;

public class ProfileActivity extends SwipeBackToHomeActivity<ProfileContract.Presenter>
        implements ProfileContract.View {

    private ImageView ivAvatar;
    private TextView tvUsername;
    private TextView tvPhone;

    private View itemMyOrders;
    private View itemFavorites;
    private View itemCoupons;
    private View itemSportsReport;
    private View itemSportsDiary;
    private View itemSettings;
    private View itemContact;
    private View itemAbout;
    private TextView btnLogout;

    @Override
    protected ProfileContract.Presenter createPresenter() {
        return new ProfilePresenter(AppApplication.getInstance().getSessionManager());
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_profile;
    }

    @Override
    protected void initViews() {
        ivAvatar = findViewById(R.id.iv_avatar);
        tvUsername = findViewById(R.id.tv_username);
        tvPhone = findViewById(R.id.tv_phone);

        itemMyOrders = findViewById(R.id.item_my_orders);
        itemFavorites = findViewById(R.id.item_favorites);
        itemCoupons = findViewById(R.id.item_coupons);
        itemSportsReport = findViewById(R.id.item_sports_report);
        itemSportsDiary = findViewById(R.id.ll_sports_diary);
        itemSettings = findViewById(R.id.iv_settings);
        itemContact = findViewById(R.id.item_contact);
        itemAbout = findViewById(R.id.item_about);
        btnLogout = findViewById(R.id.btn_logout);

        setupClickListeners();
    }

    @Override
    protected void initData() {
        presenter.attachView(this);
        presenter.loadUserInfo();
    }

    private void setupClickListeners() {
        // 我的预约
        if (itemMyOrders != null) {
            itemMyOrders.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ProfileActivity.this, OrderListActivity.class);
                    startActivity(intent);
                }
            });
        }

        // 收藏场馆
        if (itemFavorites != null) {
            itemFavorites.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openServiceCenter("场馆收藏");
                }
            });
        }

        // 优惠券
        if (itemCoupons != null) {
            itemCoupons.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openServiceCenter("惠民券包");
                }
            });
        }

        // 运动报告
        if (itemSportsReport != null) {
            itemSportsReport.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openServiceCenter("运动报告");
                }
            });
        }

        if (itemSportsDiary != null) {
            itemSportsDiary.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openServiceCenter("运动打卡");
                }
            });
        }

        if (itemSettings != null) {
            itemSettings.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openServiceCenter("账号设置");
                }
            });
        }

        // 联系客服
        if (itemContact != null) {
            itemContact.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openServiceCenter("客服中心");
                }
            });
        }

        // 关于
        if (itemAbout != null) {
            itemAbout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openServiceCenter("关于平台");
                }
            });
        }

        // 退出登录
        if (btnLogout != null) {
            btnLogout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    presenter.logout();
                }
            });
        }
    }

    private void openServiceCenter(String focus) {
        Intent intent = new Intent(ProfileActivity.this, ServiceCenterActivity.class);
        intent.putExtra(ServiceCenterActivity.EXTRA_FOCUS, focus);
        startActivity(intent);
    }

    // --------------- ProfileContract.View ---------------

    @Override
    public void showUserInfo(User user) {
        if (tvUsername != null) {
            tvUsername.setText(user.getName());
        }
        if (tvPhone != null) {
            tvPhone.setText(user.getPhone());
        }

        // Try to load avatar from drawable by name
        if (ivAvatar != null && user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            int resId = getResources().getIdentifier(
                    user.getAvatar(), "drawable", getPackageName());
            if (resId != 0) {
                ivAvatar.setImageResource(resId);
            }
        }
    }

    @Override
    public void onLogout() {
        Intent intent = new Intent(this, getLoginActivityClass());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Resolve the LoginActivity class reflectively to avoid compile-time dependency
     * on the Login module. Falls back to a class name lookup if reflection fails.
     */
    private Class<?> getLoginActivityClass() {
        try {
            return Class.forName("com.example.sportsvenuebooking.view.login.LoginActivity");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("LoginActivity not found", e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
    }
}
