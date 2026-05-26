package com.example.sportsvenuebooking.view.admin;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.model.UserRole;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.repository.OrderRepository;
import com.example.sportsvenuebooking.repository.UserRepository;
import com.example.sportsvenuebooking.repository.VenueRepository;

import java.util.ArrayList;
import java.util.List;

public class SuperAdminActivity extends AppCompatActivity {

    private VenueRepository venueRepo;
    private OrderRepository orderRepo;
    private UserRepository userRepo;

    private TextView tvTotalVenues;
    private TextView tvTotalOrders;
    private TextView tvTotalRevenue;

    private VenueAdapter venueAdapter;
    private OrderMiniAdapter orderAdapter;

    private RecyclerView rvVenues;
    private RecyclerView rvOrders;
    private LinearLayout llAdmins;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        User currentUser = AppApplication.getInstance().getSessionManager().getCurrentUser();
        if (currentUser == null || currentUser.getRole() != UserRole.SUPER_ADMIN) {
            Toast.makeText(this, "您没有超级管理员权限", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        venueRepo = new VenueRepository(AppApplication.getInstance().getDataSource());
        orderRepo = new OrderRepository(AppApplication.getInstance().getDataSource());
        userRepo = new UserRepository(AppApplication.getInstance().getDataSource());

        setupViews();
        loadData();
    }

    private void setupViews() {
        float density = getResources().getDisplayMetrics().density;
        int dp16 = (int) (16 * density + 0.5f);
        int dp12 = (int) (12 * density + 0.5f);
        int dp8 = (int) (8 * density + 0.5f);
        int dp4 = (int) (4 * density + 0.5f);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // Toolbar
        Toolbar toolbar = new Toolbar(this);
        toolbar.setTitle("超级管理员");
        toolbar.setTitleTextColor(0xFFFFFFFF);
        toolbar.setBackgroundColor(0xFFD32F2F);
        rootLayout.addView(toolbar);

        // NestedScrollView for the content
        NestedScrollView scrollView = new NestedScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1.0f));

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp16, dp12, dp16, dp16);

        // ===================== Stats Section =====================
        TextView tvStatsHeader = createSectionHeader("数据概览");
        contentLayout.addView(tvStatsHeader);

        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        statsRow.setPadding(0, dp8, 0, dp12);
        statsRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Total venues
        LinearLayout venueStat = createStatItem("总场馆", "0");
        tvTotalVenues = (TextView) ((LinearLayout) venueStat.getChildAt(1)).getChildAt(0);
        statsRow.addView(venueStat);

        // Total orders
        LinearLayout orderStat = createStatItem("总订单", "0");
        tvTotalOrders = (TextView) ((LinearLayout) orderStat.getChildAt(1)).getChildAt(0);
        statsRow.addView(orderStat);

        // Total revenue
        LinearLayout revenueStat = createStatItem("总收入", "¥0");
        tvTotalRevenue = (TextView) ((LinearLayout) revenueStat.getChildAt(1)).getChildAt(0);
        statsRow.addView(revenueStat);

        contentLayout.addView(statsRow);

        // ===================== Venues Section =====================
        addDivider(contentLayout, density);

        TextView tvVenuesHeader = createSectionHeader("全部场馆");
        contentLayout.addView(tvVenuesHeader);

        rvVenues = new RecyclerView(this);
        rvVenues.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp16 * 20)); // max ~320dp
        rvVenues.setNestedScrollingEnabled(false);
        rvVenues.setLayoutManager(new LinearLayoutManager(this));
        venueAdapter = new VenueAdapter();
        rvVenues.setAdapter(venueAdapter);
        contentLayout.addView(rvVenues);

        // ===================== Orders Section =====================
        addDivider(contentLayout, density);

        TextView tvOrdersHeader = createSectionHeader("全部订单");
        contentLayout.addView(tvOrdersHeader);

        rvOrders = new RecyclerView(this);
        rvOrders.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp16 * 25)); // max ~400dp
        rvOrders.setNestedScrollingEnabled(false);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderMiniAdapter();
        rvOrders.setAdapter(orderAdapter);
        contentLayout.addView(rvOrders);

        // ===================== Admin Management Section =====================
        addDivider(contentLayout, density);

        TextView tvAdminsHeader = createSectionHeader("管理员管理");
        contentLayout.addView(tvAdminsHeader);

        llAdmins = new LinearLayout(this);
        llAdmins.setOrientation(LinearLayout.VERTICAL);
        llAdmins.setPadding(0, dp8, 0, 0);
        contentLayout.addView(llAdmins);

        scrollView.addView(contentLayout);
        rootLayout.addView(scrollView);
        setContentView(rootLayout);
    }

    private TextView createSectionHeader(String title) {
        float density = getResources().getDisplayMetrics().density;
        int dp8 = (int) (8 * density + 0.5f);

        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(18);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setTextColor(0xFF212121);
        tv.setPadding(0, dp8, 0, dp8);
        return tv;
    }

    private LinearLayout createStatItem(String label, String value) {
        float density = getResources().getDisplayMetrics().density;
        int dp4 = (int) (4 * density + 0.5f);

        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(12);
        tvLabel.setTextColor(0xFF757575);
        tvLabel.setPadding(0, 0, 0, dp4);
        block.addView(tvLabel);

        LinearLayout valueRow = new LinearLayout(this);
        valueRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView tvValue = new TextView(this);
        tvValue.setText(value);
        tvValue.setTextSize(16);
        tvValue.setTypeface(null, android.graphics.Typeface.BOLD);
        tvValue.setTextColor(0xFFD32F2F);
        valueRow.addView(tvValue);
        block.addView(valueRow);

        return block;
    }

    private void addDivider(LinearLayout parent, float density) {
        int dp8 = (int) (8 * density + 0.5f);

        View divider = new View(this);
        divider.setBackgroundColor(0xFFE0E0E0);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (1 * density + 0.5f));
        params.setMargins(0, dp8, 0, dp8);
        divider.setLayoutParams(params);
        parent.addView(divider);
    }

    private void loadData() {
        // Load all venues
        venueRepo.getAllVenues(new VenueRepository.VenueListCallback() {
            @Override
            public void onSuccess(List<Venue> venues) {
                venueAdapter.setVenues(venues);
                tvTotalVenues.setText(String.valueOf(venues.size()));
            }
        });

        // Load all orders
        orderRepo.getAllOrders(new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                orderAdapter.setOrders(orders);
                tvTotalOrders.setText(String.valueOf(orders.size()));

                double totalRevenue = 0.0;
                for (Order order : orders) {
                    if (order.getStatus() == OrderStatus.CONFIRMED
                            || order.getStatus() == OrderStatus.USED) {
                        totalRevenue += order.getAmount();
                    }
                }
                tvTotalRevenue.setText("¥" + String.format("%.2f", totalRevenue));
            }
        });

        // Load admin users (synchronous)
        List<User> allUsers = userRepo.getAllUsers();
        buildAdminList(allUsers);
    }

    private void buildAdminList(List<User> allUsers) {
        float density = getResources().getDisplayMetrics().density;
        int dp12 = (int) (12 * density + 0.5f);
        int dp8 = (int) (8 * density + 0.5f);
        int dp4 = (int) (4 * density + 0.5f);

        llAdmins.removeAllViews();

        boolean hasAdmin = false;
        for (User user : allUsers) {
            if (user.getRole() == UserRole.VENUE_ADMIN) {
                hasAdmin = true;
                LinearLayout adminCard = new LinearLayout(this);
                adminCard.setOrientation(LinearLayout.VERTICAL);
                adminCard.setPadding(dp12, dp12, dp12, dp12);
                adminCard.setBackgroundColor(0xFFFFFFFF);
                adminCard.setElevation(1 * density);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                cardParams.setMargins(0, 0, 0, dp8);
                adminCard.setLayoutParams(cardParams);

                TextView tvName = new TextView(this);
                tvName.setText(user.getName());
                tvName.setTextSize(15);
                tvName.setTypeface(null, android.graphics.Typeface.BOLD);
                tvName.setTextColor(0xFF212121);
                tvName.setPadding(0, 0, 0, dp4);
                adminCard.addView(tvName);

                TextView tvPhone = new TextView(this);
                tvPhone.setText("电话: " + user.getPhone());
                tvPhone.setTextSize(13);
                tvPhone.setTextColor(0xFF757575);
                tvPhone.setPadding(0, 0, 0, dp4);
                adminCard.addView(tvPhone);

                TextView tvVenueId = new TextView(this);
                tvVenueId.setText("管理场馆ID: " + (user.getVenueId() != null
                        ? user.getVenueId() : "未分配"));
                tvVenueId.setTextSize(12);
                tvVenueId.setTextColor(0xFF9E9E9E);
                adminCard.addView(tvVenueId);

                llAdmins.addView(adminCard);
            }
        }

        if (!hasAdmin) {
            TextView tvNoAdmin = new TextView(this);
            tvNoAdmin.setText("暂无场馆管理员");
            tvNoAdmin.setTextSize(14);
            tvNoAdmin.setTextColor(0xFF9E9E9E);
            tvNoAdmin.setPadding(0, dp8, 0, 0);
            llAdmins.addView(tvNoAdmin);
        }
    }

    // ===================== Venue Adapter =====================

    private class VenueAdapter extends RecyclerView.Adapter<VenueAdapter.VenueViewHolder> {

        private List<Venue> venues = new ArrayList<>();

        public void setVenues(List<Venue> venues) {
            this.venues = venues;
            notifyDataSetChanged();
        }

        @Override
        public VenueViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new VenueViewHolder(createVenueItemView());
        }

        @Override
        public void onBindViewHolder(VenueViewHolder holder, int position) {
            holder.bind(venues.get(position));
        }

        @Override
        public int getItemCount() {
            return venues.size();
        }

        private View createVenueItemView() {
            float density = getResources().getDisplayMetrics().density;
            int dp12 = (int) (12 * density + 0.5f);
            int dp8 = (int) (8 * density + 0.5f);
            int dp4 = (int) (4 * density + 0.5f);

            LinearLayout card = new LinearLayout(SuperAdminActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp12, dp10(density), dp12, dp10(density));
            card.setBackgroundColor(0xFFFFFFFF);
            card.setElevation(1 * density);

            RecyclerView.LayoutParams cardParams = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, dp4);
            card.setLayoutParams(cardParams);

            TextView tvName = new TextView(SuperAdminActivity.this);
            tvName.setTextSize(14);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);
            tvName.setTextColor(0xFF212121);
            tvName.setPadding(0, 0, 0, dp4);
            tvName.setTag("v_name");
            card.addView(tvName);

            LinearLayout detailRow = new LinearLayout(SuperAdminActivity.this);
            detailRow.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvType = new TextView(SuperAdminActivity.this);
            tvType.setTextSize(12);
            tvType.setTextColor(0xFF757575);
            tvType.setTag("v_type");
            detailRow.addView(tvType);

            View dotSep = new View(SuperAdminActivity.this);
            dotSep.setLayoutParams(new LinearLayout.LayoutParams(dp4, dp4));
            detailRow.addView(dotSep);

            TextView tvAddress = new TextView(SuperAdminActivity.this);
            tvAddress.setTextSize(12);
            tvAddress.setTextColor(0xFF757575);
            tvAddress.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
            tvAddress.setTag("v_address");
            detailRow.addView(tvAddress);

            card.addView(detailRow);

            return card;
        }

        private int dp10(float density) {
            return (int) (10 * density + 0.5f);
        }

        class VenueViewHolder extends RecyclerView.ViewHolder {
            private TextView tvName;
            private TextView tvType;
            private TextView tvAddress;

            VenueViewHolder(View itemView) {
                super(itemView);
                LinearLayout card = (LinearLayout) itemView;
                tvName = findTaggedChild(card, "v_name");
                tvType = findTaggedChild(card, "v_type");
                tvAddress = findTaggedChild(card, "v_address");
            }

            private <T extends View> T findTaggedChild(ViewGroup parent, String tag) {
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (tag.equals(child.getTag())) {
                        return (T) child;
                    }
                    if (child instanceof ViewGroup) {
                        T found = findTaggedChild((ViewGroup) child, tag);
                        if (found != null) return found;
                    }
                }
                return null;
            }

            void bind(Venue venue) {
                tvName.setText(venue.getName());
                tvType.setText(venue.getType().getDisplayName());
                tvAddress.setText(venue.getAddress());
            }
        }
    }

    // ===================== Order Mini Adapter =====================

    private class OrderMiniAdapter extends RecyclerView.Adapter<OrderMiniAdapter.OrderMiniViewHolder> {

        private List<Order> orders = new ArrayList<>();

        public void setOrders(List<Order> orders) {
            this.orders = orders;
            notifyDataSetChanged();
        }

        @Override
        public OrderMiniViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new OrderMiniViewHolder(createOrderMiniItemView());
        }

        @Override
        public void onBindViewHolder(OrderMiniViewHolder holder, int position) {
            holder.bind(orders.get(position));
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        private View createOrderMiniItemView() {
            float density = getResources().getDisplayMetrics().density;
            int dp12 = (int) (12 * density + 0.5f);
            int dp8 = (int) (8 * density + 0.5f);
            int dp4 = (int) (4 * density + 0.5f);

            LinearLayout card = new LinearLayout(SuperAdminActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp12, dp10(density), dp12, dp10(density));
            card.setBackgroundColor(0xFFFFFFFF);
            card.setElevation(1 * density);

            RecyclerView.LayoutParams cardParams = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, dp4);
            card.setLayoutParams(cardParams);

            // Row: venue name + status
            LinearLayout row1 = new LinearLayout(SuperAdminActivity.this);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            row1.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView tvVenue = new TextView(SuperAdminActivity.this);
            tvVenue.setTextSize(13);
            tvVenue.setTypeface(null, android.graphics.Typeface.BOLD);
            tvVenue.setTextColor(0xFF212121);
            tvVenue.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
            tvVenue.setTag("o_venue");
            row1.addView(tvVenue);

            TextView tvStatus = new TextView(SuperAdminActivity.this);
            tvStatus.setTextSize(11);
            tvStatus.setPadding(dp8, dp2(density), dp8, dp2(density));
            tvStatus.setTag("o_status");
            row1.addView(tvStatus);

            card.addView(row1);

            // Row: date/time + amount
            LinearLayout row2 = new LinearLayout(SuperAdminActivity.this);
            row2.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvDateTime = new TextView(SuperAdminActivity.this);
            tvDateTime.setTextSize(12);
            tvDateTime.setTextColor(0xFF757575);
            tvDateTime.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
            tvDateTime.setTag("o_datetime");
            row2.addView(tvDateTime);

            TextView tvAmount = new TextView(SuperAdminActivity.this);
            tvAmount.setTextSize(13);
            tvAmount.setTextColor(0xFFF57C00);
            tvAmount.setTypeface(null, android.graphics.Typeface.BOLD);
            tvAmount.setTag("o_amount");
            row2.addView(tvAmount);

            card.addView(row2);

            return card;
        }

        private int dp10(float density) {
            return (int) (10 * density + 0.5f);
        }

        private int dp2(float density) {
            return (int) (2 * density + 0.5f);
        }

        class OrderMiniViewHolder extends RecyclerView.ViewHolder {
            private TextView tvVenue;
            private TextView tvStatus;
            private TextView tvDateTime;
            private TextView tvAmount;

            OrderMiniViewHolder(View itemView) {
                super(itemView);
                LinearLayout card = (LinearLayout) itemView;
                tvVenue = findTaggedChildRecursive(card, "o_venue");
                tvStatus = findTaggedChildRecursive(card, "o_status");
                tvDateTime = findTaggedChildRecursive(card, "o_datetime");
                tvAmount = findTaggedChildRecursive(card, "o_amount");
            }

            private <T extends View> T findTaggedChildRecursive(ViewGroup parent, String tag) {
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (tag.equals(child.getTag())) {
                        return (T) child;
                    }
                    if (child instanceof ViewGroup) {
                        T found = findTaggedChildRecursive((ViewGroup) child, tag);
                        if (found != null) return found;
                    }
                }
                return null;
            }

            void bind(Order order) {
                tvVenue.setText(order.getVenueName());
                tvDateTime.setText(order.getDate() + " "
                        + order.getStartTime() + "-" + order.getEndTime());
                tvAmount.setText("¥" + String.format("%.2f", order.getAmount()));

                OrderStatus status = order.getStatus();
                tvStatus.setText(status.getDisplayName());
                tvStatus.setBackgroundColor(getStatusColor(status));
            }

            private int getStatusColor(OrderStatus status) {
                switch (status) {
                    case PENDING:
                        return 0xFFFFF3E0;
                    case CONFIRMED:
                        return 0xFFC8E6C9;
                    case USED:
                        return 0xFFBBDEFB;
                    case CANCELLED:
                        return 0xFFFFCDD2;
                    case REFUNDING:
                        return 0xFFFFF9C4;
                    case REFUNDED:
                        return 0xFFE0E0E0;
                    default:
                        return 0xFFE0E0E0;
                }
            }
        }
    }
}
