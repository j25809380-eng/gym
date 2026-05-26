package com.example.sportsvenuebooking.view.admin;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.repository.OrderRepository;
import com.example.sportsvenuebooking.repository.SessionRepository;
import com.example.sportsvenuebooking.repository.UserRepository;
import com.example.sportsvenuebooking.utils.DateUtils;
import com.example.sportsvenuebooking.utils.OrderStateMachine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminOrderActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private OrderAdapter adapter;
    private TextView tvTodayCount;
    private TextView tvTodayRevenue;

    private OrderRepository orderRepo;
    private SessionRepository sessionRepo;
    private Map<String, String> userIdToNameMap;

    private String venueId;
    private String today;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        venueId = getIntent().getStringExtra("venueId");
        if (venueId == null || venueId.isEmpty()) {
            Toast.makeText(this, "缺少场馆ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        today = DateUtils.getToday();
        orderRepo = new OrderRepository(AppApplication.getInstance().getDataSource());
        sessionRepo = new SessionRepository(AppApplication.getInstance().getDataSource());

        buildUserIdNameMap();

        setupViews();
        loadOrders();
    }

    private void buildUserIdNameMap() {
        userIdToNameMap = new HashMap<>();
        List<User> allUsers = new UserRepository(AppApplication.getInstance().getDataSource())
                .getAllUsers();
        for (User user : allUsers) {
            userIdToNameMap.put(user.getId(), user.getName());
        }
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
        toolbar.setTitle("场馆预约管理");
        toolbar.setTitleTextColor(0xFFFFFFFF);
        toolbar.setBackgroundColor(0xFF1976D2);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        rootLayout.addView(toolbar);

        // Stats header
        LinearLayout statsLayout = new LinearLayout(this);
        statsLayout.setOrientation(LinearLayout.HORIZONTAL);
        statsLayout.setPadding(dp16, dp12, dp16, dp12);
        statsLayout.setBackgroundColor(0xFFE3F2FD);
        statsLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Today booking count
        LinearLayout countBlock = createStatBlock("今日预约", "0");
        tvTodayCount = (TextView) ((LinearLayout) countBlock.getChildAt(1)).getChildAt(0);
        statsLayout.addView(countBlock);

        // Spacer between stats
        View statSpacer = new View(this);
        statSpacer.setLayoutParams(new LinearLayout.LayoutParams(dp16, 1));
        statsLayout.addView(statSpacer);

        // Today revenue
        LinearLayout revenueBlock = createStatBlock("今日收入", "¥0.00");
        tvTodayRevenue = (TextView) ((LinearLayout) revenueBlock.getChildAt(1)).getChildAt(0);
        statsLayout.addView(revenueBlock);

        rootLayout.addView(statsLayout);

        // RecyclerView
        rvOrders = new RecyclerView(this);
        rvOrders.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        rvOrders.setPadding(dp16, dp8, dp16, dp16);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter();
        rvOrders.setAdapter(adapter);

        rootLayout.addView(rvOrders);
        setContentView(rootLayout);
    }

    private LinearLayout createStatBlock(String label, String value) {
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
        tvValue.setTextSize(18);
        tvValue.setTypeface(null, android.graphics.Typeface.BOLD);
        tvValue.setTextColor(0xFF1976D2);
        valueRow.addView(tvValue);
        block.addView(valueRow);

        return block;
    }

    private void loadOrders() {
        orderRepo.getOrdersByVenue(venueId, new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                adapter.setOrders(orders);
                updateStats(orders);
            }
        });
    }

    private void updateStats(List<Order> orders) {
        int todayCount = 0;
        double todayRevenue = 0.0;

        for (Order order : orders) {
            if (today.equals(order.getDate())) {
                todayCount++;
                if (order.getStatus() == OrderStatus.CONFIRMED
                        || order.getStatus() == OrderStatus.USED) {
                    todayRevenue += order.getAmount();
                }
            }
        }

        tvTodayCount.setText(String.valueOf(todayCount));
        tvTodayRevenue.setText("¥" + String.format("%.2f", todayRevenue));
    }

    // ===================== RecyclerView Adapter =====================

    private class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

        private List<Order> orders = new ArrayList<>();

        public void setOrders(List<Order> orders) {
            this.orders = orders;
            notifyDataSetChanged();
        }

        @Override
        public OrderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new OrderViewHolder(createOrderItemView());
        }

        @Override
        public void onBindViewHolder(OrderViewHolder holder, int position) {
            holder.bind(orders.get(position));
        }

        @Override
        public int getItemCount() {
            return orders.size();
        }

        private View createOrderItemView() {
            float density = getResources().getDisplayMetrics().density;
            int dp12 = (int) (12 * density + 0.5f);
            int dp8 = (int) (8 * density + 0.5f);
            int dp4 = (int) (4 * density + 0.5f);

            LinearLayout card = new LinearLayout(AdminOrderActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp12, dp12, dp12, dp12);
            card.setBackgroundColor(0xFFFFFFFF);
            card.setElevation(2 * density);

            RecyclerView.LayoutParams cardParams = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, dp8);
            card.setLayoutParams(cardParams);

            // Row 1: User name + Status badge
            LinearLayout row1 = new LinearLayout(AdminOrderActivity.this);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            row1.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView tvUser = new TextView(AdminOrderActivity.this);
            tvUser.setTextSize(15);
            tvUser.setTypeface(null, android.graphics.Typeface.BOLD);
            tvUser.setTextColor(0xFF212121);
            tvUser.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
            tvUser.setTag("user");
            row1.addView(tvUser);

            TextView tvStatus = new TextView(AdminOrderActivity.this);
            tvStatus.setTextSize(12);
            tvStatus.setPadding(dp8, dp4, dp8, dp4);
            tvStatus.setTag("status");
            row1.addView(tvStatus);

            card.addView(row1);

            // Row 2: Date and time
            TextView tvDateTime = new TextView(AdminOrderActivity.this);
            tvDateTime.setTextSize(13);
            tvDateTime.setTextColor(0xFF616161);
            tvDateTime.setPadding(0, dp4, 0, dp4);
            tvDateTime.setTag("datetime");
            card.addView(tvDateTime);

            // Row 3: Amount
            TextView tvAmount = new TextView(AdminOrderActivity.this);
            tvAmount.setTextSize(14);
            tvAmount.setTextColor(0xFFF57C00);
            tvAmount.setTypeface(null, android.graphics.Typeface.BOLD);
            tvAmount.setPadding(0, 0, 0, dp4);
            tvAmount.setTag("amount");
            card.addView(tvAmount);

            // Row 4: Action buttons
            LinearLayout btnRow = new LinearLayout(AdminOrderActivity.this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(android.view.Gravity.END);
            btnRow.setTag("btnRow");
            card.addView(btnRow);

            return card;
        }

        class OrderViewHolder extends RecyclerView.ViewHolder {

            private TextView tvUser;
            private TextView tvStatus;
            private TextView tvDateTime;
            private TextView tvAmount;
            private LinearLayout btnRow;

            OrderViewHolder(View itemView) {
                super(itemView);
                LinearLayout card = (LinearLayout) itemView;
                tvUser = findTaggedView(card, "user");
                tvStatus = findTaggedView(card, "status");
                tvDateTime = findTaggedView(card, "datetime");
                tvAmount = findTaggedView(card, "amount");
                btnRow = (LinearLayout) findTaggedView(card, "btnRow");
            }

            private <T extends View> T findTaggedView(ViewGroup parent, String tag) {
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (tag.equals(child.getTag())) {
                        return (T) child;
                    }
                }
                return null;
            }

            void bind(final Order order) {
                String userName = userIdToNameMap.get(order.getUserId());
                if (userName == null) {
                    userName = "用户:" + order.getUserId();
                }
                tvUser.setText(userName);

                tvDateTime.setText(order.getDate() + " " + order.getStartTime()
                        + "-" + order.getEndTime());

                tvAmount.setText("¥" + String.format("%.2f", order.getAmount()));

                OrderStatus status = order.getStatus();
                tvStatus.setText(status.getDisplayName());
                tvStatus.setBackgroundColor(getStatusColor(status));

                // Clear previous action buttons
                btnRow.removeAllViews();

                float density = getResources().getDisplayMetrics().density;
                int dp8 = (int) (8 * density + 0.5f);

                // Show action buttons based on status
                if (status == OrderStatus.CONFIRMED) {
                    Button btnConfirmUse = createSmallButton("确认到场");
                    btnConfirmUse.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            handleConfirmUse(order);
                        }
                    });
                    btnRow.addView(btnConfirmUse);
                } else if (status == OrderStatus.REFUNDING) {
                    Button btnApproveRefund = createSmallButton("审核退款");
                    btnApproveRefund.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            handleApproveRefund(order);
                        }
                    });
                    btnRow.addView(btnApproveRefund);
                }
            }

            private Button createSmallButton(String text) {
                float density = getResources().getDisplayMetrics().density;
                int dp8 = (int) (8 * density + 0.5f);
                int dp4 = (int) (4 * density + 0.5f);

                Button btn = new Button(AdminOrderActivity.this);
                btn.setText(text);
                btn.setTextSize(12);
                btn.setPadding(dp8, dp4, dp8, dp4);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                params.setMargins(dp4, 0, 0, 0);
                btn.setLayoutParams(params);
                return btn;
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

    // ===================== Action Handlers =====================

    private void handleConfirmUse(Order order) {
        if (!OrderStateMachine.transition(order, OrderStateMachine.Action.CONFIRM_USE)) {
            Toast.makeText(this, "无法确认到场", Toast.LENGTH_SHORT).show();
            return;
        }
        orderRepo.updateOrderStatus(order.getId(), OrderStatus.USED);
        Toast.makeText(this, "已确认到场", Toast.LENGTH_SHORT).show();
        adapter.notifyDataSetChanged();
        refreshStats();
    }

    private void handleApproveRefund(Order order) {
        if (!OrderStateMachine.transition(order, OrderStateMachine.Action.APPROVE_REFUND)) {
            Toast.makeText(this, "无法审核退款", Toast.LENGTH_SHORT).show();
            return;
        }
        orderRepo.updateOrderStatus(order.getId(), OrderStatus.REFUNDED);
        sessionRepo.releaseSession(order.getSessionId());
        Toast.makeText(this, "退款已通过", Toast.LENGTH_SHORT).show();
        adapter.notifyDataSetChanged();
        refreshStats();
    }

    private void refreshStats() {
        orderRepo.getOrdersByVenue(venueId, new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                updateStats(orders);
            }
        });
    }
}
