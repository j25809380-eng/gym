package com.example.sportsvenuebooking.view.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.model.UserRole;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.repository.VenueRepository;

public class AdminVenueActivity extends AppCompatActivity {

    private TextView tvVenueName;
    private TextView tvVenueAddress;
    private TextView tvVenuePhone;
    private TextView tvVenueDescription;
    private Button btnViewOrders;
    private Button btnLogout;

    private String venueId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        User currentUser = AppApplication.getInstance().getSessionManager().getCurrentUser();
        if (currentUser == null || currentUser.getRole() != UserRole.VENUE_ADMIN) {
            Toast.makeText(this, "您没有场馆管理员权限", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        venueId = currentUser.getVenueId();
        if (venueId == null || venueId.isEmpty()) {
            Toast.makeText(this, "未关联场馆信息", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupViews();
        loadVenueInfo();
    }

    private void setupViews() {
        float density = getResources().getDisplayMetrics().density;
        int dp16 = (int) (16 * density + 0.5f);
        int dp12 = (int) (12 * density + 0.5f);
        int dp8 = (int) (8 * density + 0.5f);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setPadding(dp16, dp16, dp16, dp16);
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Venue name - 22sp bold
        tvVenueName = new TextView(this);
        tvVenueName.setTextSize(22);
        tvVenueName.setTypeface(null, android.graphics.Typeface.BOLD);
        tvVenueName.setTextColor(0xFF212121);
        tvVenueName.setPadding(0, 0, 0, dp12);
        tvVenueName.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        rootLayout.addView(tvVenueName);

        // Address
        tvVenueAddress = new TextView(this);
        tvVenueAddress.setTextSize(14);
        tvVenueAddress.setTextColor(0xFF757575);
        tvVenueAddress.setPadding(0, 0, 0, dp8);
        tvVenueAddress.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        rootLayout.addView(tvVenueAddress);

        // Phone
        tvVenuePhone = new TextView(this);
        tvVenuePhone.setTextSize(14);
        tvVenuePhone.setTextColor(0xFF757575);
        tvVenuePhone.setPadding(0, 0, 0, dp8);
        tvVenuePhone.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        rootLayout.addView(tvVenuePhone);

        // Description
        tvVenueDescription = new TextView(this);
        tvVenueDescription.setTextSize(14);
        tvVenueDescription.setTextColor(0xFF616161);
        tvVenueDescription.setPadding(0, 0, 0, dp16);
        tvVenueDescription.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        rootLayout.addView(tvVenueDescription);

        // Separator
        View separator = new View(this);
        separator.setBackgroundColor(0xFFE0E0E0);
        LinearLayout.LayoutParams sepParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density + 0.5f));
        sepParams.setMargins(0, 0, 0, dp16);
        separator.setLayoutParams(sepParams);
        rootLayout.addView(separator);

        // Button: 查看本场馆预约
        btnViewOrders = new Button(this);
        btnViewOrders.setText("查看本场馆预约");
        btnViewOrders.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        btnViewOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminVenueActivity.this, AdminOrderActivity.class);
                intent.putExtra("venueId", venueId);
                startActivity(intent);
            }
        });
        rootLayout.addView(btnViewOrders);

        // Spacer
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp8));
        rootLayout.addView(spacer);

        // Button: 退出登录
        btnLogout = new Button(this);
        btnLogout.setText("退出登录");
        btnLogout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppApplication.getInstance().getSessionManager().clearAll();
                Intent intent = new Intent(AdminVenueActivity.this,
                        com.example.sportsvenuebooking.view.login.LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
        rootLayout.addView(btnLogout);

        scrollView.addView(rootLayout);
        setContentView(scrollView);
    }

    private void loadVenueInfo() {
        new VenueRepository(AppApplication.getInstance().getDataSource())
                .getVenueById(venueId, new VenueRepository.VenueCallback() {
                    @Override
                    public void onSuccess(Venue venue) {
                        tvVenueName.setText(venue.getName());
                        tvVenueAddress.setText("地址: " + venue.getAddress());
                        tvVenuePhone.setText("电话: " + venue.getPhone());
                        tvVenueDescription.setText(venue.getDescription());
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(AdminVenueActivity.this,
                                message, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
