package com.example.sportsvenuebooking.view.home;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.repository.LocalJsonDataSource;
import com.example.sportsvenuebooking.utils.VenueImageResolver;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.order.OrderListActivity;
import com.example.sportsvenuebooking.view.profile.ProfileActivity;
import com.example.sportsvenuebooking.view.service.ServiceCenterActivity;
import com.example.sportsvenuebooking.view.venue.VenueListActivity;
import com.example.sportsvenuebooking.view.venue.VenueMapActivity;

import java.util.List;
import java.util.Locale;

public class HomeActivity extends BaseActivity<Object> {

    private GridLayout gridServices;
    private LinearLayout llRecommendations;
    private View btnHomeVenues;
    private View btnHomeOrders;
    private View btnHomeProfile;
    private View cardQuickBooking;
    private View heroCard;
    private LinearLayout llFeaturedSpots;
    private TextView tvVenueStats;
    private TextView tvSessionStats;
    private LocalJsonDataSource dataSource;

    @Override
    protected Object createPresenter() {
        return new Object();
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_home;
    }

    @Override
    protected void initViews() {
        gridServices = findViewById(R.id.grid_home_services);
        llRecommendations = findViewById(R.id.ll_home_recommendations);
        btnHomeVenues = findViewById(R.id.btn_home_venues);
        btnHomeOrders = findViewById(R.id.btn_home_orders);
        btnHomeProfile = findViewById(R.id.btn_home_profile);
        cardQuickBooking = findViewById(R.id.card_quick_booking);
        heroCard = findViewById(R.id.home_hero_card);
        llFeaturedSpots = findViewById(R.id.ll_featured_spots);
        tvVenueStats = findViewById(R.id.tv_home_stat_venues);
        tvSessionStats = findViewById(R.id.tv_home_stat_sessions);

        if (cardQuickBooking != null) {
            cardQuickBooking.setOnClickListener(v -> openVenues());
        }

        if (btnHomeVenues != null) btnHomeVenues.setOnClickListener(v -> openVenues());
        if (btnHomeOrders != null) btnHomeOrders.setOnClickListener(v -> openOrders());
        if (btnHomeProfile != null) btnHomeProfile.setOnClickListener(v -> openProfile());

        playEntranceMotion();
    }

    @Override
    protected void initData() {
        dataSource = AppApplication.getInstance().getDataSource();
        bindRealStats();
        gridServices.removeAllViews();
        llRecommendations.removeAllViews();
        renderFeaturedSpots();

        addService("场馆预约", "篮球、羽毛球、游泳等热门项目", this::openVenues);
        addService("实时地图", "查看当前位置和附近场馆分布", this::openMap);
        addService("赛事活动", "企业赛、社区赛、亲子运动会", () -> openService("赛事活动"));
        addService("培训课程", "教练课、公益课、青少年课程", () -> openService("培训课程"));
        addService("惠民礼包", "免费券、满减券、低峰时段券", () -> openService("惠民礼包"));
        addService("体测预约", "体测预约、报告查看和建议", () -> openService("体测预约"));

        addRecommendation("天河篮球中心", "今晚 18:00 后仍有可约场次，适合临时开约。", true);
        addRecommendation("白云瑜伽普拉提馆", "工作日午间课程开放预约，节奏更松弛。", false);
        addRecommendation("本周企业杯三人篮球赛", "赛事活动报名中，适合组队参赛。", false);
    }

    private void bindRealStats() {
        List<Venue> venues = dataSource != null ? dataSource.getVenues() : null;
        List<Session> sessions = dataSource != null ? dataSource.getSessions() : null;

        int venueCount = venues == null ? 0 : venues.size();
        int availableSessions = 0;
        if (sessions != null) {
            for (Session session : sessions) {
                if (session != null && !session.isFull()) {
                    availableSessions++;
                }
            }
        }

        if (tvVenueStats != null) {
            tvVenueStats.setText(String.format(Locale.getDefault(), "%d", venueCount));
        }
        if (tvSessionStats != null) {
            tvSessionStats.setText(String.format(Locale.getDefault(), "%d", availableSessions));
        }
    }

    private void addService(String title, String desc, Runnable action) {
        LinearLayout card = createCard();
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(0, 0, dp(8), dp(8));
        card.setLayoutParams(params);
        card.setForeground(getDrawable(android.R.drawable.list_selector_background));

        TextView titleView = makeText(title, 17, "#222222");
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        TextView descView = makeText(desc, 13, "#666666");
        descView.setPadding(0, dp(6), 0, 0);
        card.addView(titleView);
        card.addView(descView);
        card.setOnClickListener(v -> action.run());
        gridServices.addView(card);
    }

    private void addRecommendation(String title, String desc, boolean primary) {
        LinearLayout card = createCard();
        card.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        card.setForeground(getDrawable(android.R.drawable.list_selector_background));
        card.setBackgroundColor(primary ? Color.parseColor("#F5F8FF") : Color.WHITE);
        if (primary) {
            card.setPadding(dp(18), dp(18), dp(18), dp(18));
        }
        card.setOnClickListener(v -> {
            if (primary) {
                openVenues();
            } else {
                openService("赛事活动");
            }
        });

        TextView titleView = makeText(title, 16, "#222222");
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(titleView);

        TextView descView = makeText(desc, 13, "#666666");
        descView.setPadding(0, dp(6), 0, 0);
        card.addView(descView);

        llRecommendations.addView(card);
    }

    private void renderFeaturedSpots() {
        if (llFeaturedSpots == null) {
            return;
        }
        llFeaturedSpots.removeAllViews();
        List<Venue> venues = dataSource != null ? dataSource.getVenues() : null;
        if (venues == null || venues.isEmpty()) {
            return;
        }

        int count = Math.min(3, venues.size());
        for (int i = 0; i < count; i++) {
            Venue venue = venues.get(i);
            if (venue == null) continue;
            llFeaturedSpots.addView(createFeaturedSpotCard(venue));
        }
    }

    private View createFeaturedSpotCard(Venue venue) {
        LinearLayout card = new LinearLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(220), ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, dp(12), 0);
        card.setLayoutParams(params);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_home_section_card);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setClickable(true);
        card.setForeground(getDrawable(android.R.drawable.list_selector_background));
        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.example.sportsvenuebooking.view.venue.VenueDetailActivity.class);
            intent.putExtra("venueId", venue.getId());
            startActivity(intent);
        });

        ImageView cover = new ImageView(this);
        cover.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(120)));
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        int coverRes = VenueImageResolver.resolvePrimaryImageResId(this, venue);
        if (coverRes != 0) {
            cover.setImageResource(coverRes);
        } else {
            cover.setImageResource(R.drawable.placeholder_venue);
        }
        card.addView(cover);

        TextView name = makeText(venue.getName(), 16, "#111111");
        name.setPadding(0, dp(10), 0, 0);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(name);

        TextView meta = makeText(
                venue.getType() != null ? venue.getType().getDisplayName() + " · " + venue.getOpenTime() + "-" + venue.getCloseTime() : venue.getOpenTime() + "-" + venue.getCloseTime(),
                12,
                "#6A6D7D");
        meta.setPadding(0, dp(4), 0, 0);
        card.addView(meta);

        return card;
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundColor(Color.WHITE);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(8));
        card.setLayoutParams(params);
        return card;
    }

    private TextView makeText(String text, int sp, String color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(Color.parseColor(color));
        tv.setLineSpacing(dp(2), 1.0f);
        return tv;
    }

    private void playEntranceMotion() {
        animateIn(heroCard, 0);
        animateIn(gridServices, 90);
        animateIn(llRecommendations, 150);
        animateIn(findViewById(R.id.home_bottom_bar), 200);
    }

    private void animateIn(View view, long delay) {
        if (view == null) return;
        view.setAlpha(0f);
        view.setTranslationY(dp(18));
        AnimatorSet animator = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.login_float_in);
        animator.setTarget(view);
        animator.setStartDelay(delay);
        animator.start();
    }

    private void openVenues() {
        startActivity(new Intent(this, VenueListActivity.class));
    }

    private void openMap() {
        startActivity(new Intent(this, VenueMapActivity.class));
    }

    private void openOrders() {
        startActivity(new Intent(this, OrderListActivity.class));
    }

    private void openProfile() {
        startActivity(new Intent(this, ProfileActivity.class));
    }

    private void openService(String focus) {
        Intent intent = new Intent(this, ServiceCenterActivity.class);
        intent.putExtra(ServiceCenterActivity.EXTRA_FOCUS, focus);
        startActivity(intent);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
