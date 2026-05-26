package com.example.sportsvenuebooking.view.order;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.contract.OrderContract;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.model.Review;
import com.example.sportsvenuebooking.presenter.OrderPresenter;
import com.example.sportsvenuebooking.repository.OrderRepository;
import com.example.sportsvenuebooking.repository.ReviewRepository;
import com.example.sportsvenuebooking.repository.SessionRepository;
import com.example.sportsvenuebooking.view.SwipeBackToHomeActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class OrderListActivity extends SwipeBackToHomeActivity<OrderContract.Presenter>
        implements OrderContract.View, SwipeRefreshLayout.OnRefreshListener {

    private TabLayout tlOrderStatus;
    private RecyclerView rvOrders;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView tvEmpty;

    private OrderAdapter adapter;
    private ReviewRepository reviewRepository;
    private List<Order> currentOrders;
    private String userId;

    @Override
    protected OrderContract.Presenter createPresenter() {
        AppApplication app = AppApplication.getInstance();
        return new OrderPresenter(
                new OrderRepository(app.getDataSource()),
                new SessionRepository(app.getDataSource()),
                app.getSessionManager()
        );
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_order_list;
    }

    @Override
    protected void initViews() {
        tlOrderStatus = findViewById(R.id.tl_order_status);
        rvOrders = findViewById(R.id.rv_orders);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh);
        tvEmpty = findViewById(R.id.tv_empty);

        // Setup TabLayout with 5 tabs
        if (tlOrderStatus != null) {
            tlOrderStatus.addTab(tlOrderStatus.newTab().setText("全部"));
            tlOrderStatus.addTab(tlOrderStatus.newTab().setText("待支付"));
            tlOrderStatus.addTab(tlOrderStatus.newTab().setText("已确认"));
            tlOrderStatus.addTab(tlOrderStatus.newTab().setText("已使用"));
            tlOrderStatus.addTab(tlOrderStatus.newTab().setText("已取消"));

            tlOrderStatus.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    OrderStatus status = mapTabToStatus(tab.getPosition());
                    presenter.filterByStatus(status);
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {
                }

                @Override
                public void onTabReselected(TabLayout.Tab tab) {
                }
            });
        }

        // Setup RecyclerView
        if (rvOrders != null) {
            rvOrders.setLayoutManager(new LinearLayoutManager(this));
            adapter = new OrderAdapter(this);
            adapter.setOnActionListener(new OrderAdapter.OnOrderActionListener() {
                @Override
                public void onPayClick(String orderId) {
                    presenter.payOrder(orderId);
                }

                @Override
                public void onCancelClick(String orderId) {
                    presenter.cancelOrder(orderId);
                }

                @Override
                public void onRefundClick(String orderId) {
                    presenter.requestRefund(orderId);
                }

                @Override
                public void onConfirmUseClick(String orderId) {
                    presenter.confirmUse(orderId);
                }

                @Override
                public void onReviewClick(String orderId) {
                    showReviewDialog(orderId);
                }
            });
            rvOrders.setAdapter(adapter);
        }

        // Setup SwipeRefreshLayout
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this);
        }
    }

    @Override
    protected void initData() {
        presenter.attachView(this);
        SessionManager sm = AppApplication.getInstance().getSessionManager();
        if (sm.isLoggedIn()) {
            userId = sm.getCurrentUser().getId();
            reviewRepository = new ReviewRepository(AppApplication.getInstance().getDataSource());
            presenter.loadOrders(userId);
        } else {
            showToast("请先登录");
            finish();
        }
    }

    @Override
    public void onRefresh() {
        if (userId != null) {
            presenter.loadOrders(userId);
        }
    }

    // --------------- OrderContract.View ---------------

    @Override
    public void showOrders(List<Order> orders) {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(false);
        }

        this.currentOrders = orders;

        if (orders == null || orders.isEmpty()) {
            if (tvEmpty != null) tvEmpty.setVisibility(View.VISIBLE);
            if (rvOrders != null) rvOrders.setVisibility(View.GONE);
        } else {
            if (tvEmpty != null) tvEmpty.setVisibility(View.GONE);
            if (rvOrders != null) rvOrders.setVisibility(View.VISIBLE);
            adapter.setOrders(orders);
        }
    }

    @Override
    public void onActionSuccess(String message) {
        showToast(message);
    }

    @Override
    public void onActionError(String message) {
        showToast(message);
    }

    @Override
    public void onOrderMovedToStatus(OrderStatus status, String message) {
        if (status == OrderStatus.USED && tlOrderStatus != null) {
            TabLayout.Tab usedTab = tlOrderStatus.getTabAt(3);
            if (usedTab != null) {
                usedTab.select();
            }
        }
    }

    // --------------- Review Dialog ---------------

    /**
     * Show a review dialog for the given order. Only available for USED orders.
     */
    private void showReviewDialog(String orderId) {
        Order order = findOrderById(orderId);
        if (order == null) {
            showToast("订单不存在");
            return;
        }

        // Build dialog content: RatingBar + EditText
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);

        final RatingBar ratingBar = new RatingBar(this);
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(1.0f);
        ratingBar.setRating(5.0f);
        android.widget.LinearLayout.LayoutParams rbParams =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        rbParams.gravity = android.view.Gravity.CENTER;
        ratingBar.setLayoutParams(rbParams);
        layout.addView(ratingBar);

        final EditText etComment = new EditText(this);
        etComment.setHint("分享您的体验...");
        etComment.setMinLines(3);
        etComment.setMaxLines(5);
        etComment.setGravity(android.view.Gravity.TOP);
        android.widget.LinearLayout.LayoutParams etParams =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        etParams.topMargin = 20;
        etComment.setLayoutParams(etParams);
        layout.addView(etComment);

        new MaterialAlertDialogBuilder(this)
                .setTitle("评价场馆")
                .setView(layout)
                .setPositiveButton("提交", (dialog, which) -> {
                    float rating = ratingBar.getRating();
                    String comment = etComment.getText().toString().trim();

                    Review review = new Review();
                    review.setOrderId(orderId);
                    review.setVenueId(order.getVenueId());
                    review.setUserId(userId);
                    review.setRating(rating);
                    review.setComment(comment);

                    reviewRepository.submitReview(review, new ReviewRepository.ReviewCallback() {
                        @Override
                        public void onSuccess(Review r) {
                            runOnUiThread(() -> showToast("评价成功，感谢您的反馈！"));
                        }

                        @Override
                        public void onError(String message) {
                            runOnUiThread(() -> showToast("评价失败: " + message));
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private Order findOrderById(String orderId) {
        if (currentOrders == null) return null;
        for (Order order : currentOrders) {
            if (order.getId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }

    // --------------- Helpers ---------------

    /**
     * Map tab position to OrderStatus.
     * Position 0 = null (all), 1 = PENDING, 2 = CONFIRMED, 3 = USED, 4 = CANCELLED
     */
    private OrderStatus mapTabToStatus(int position) {
        switch (position) {
            case 0:
                return null;
            case 1:
                return OrderStatus.PENDING;
            case 2:
                return OrderStatus.CONFIRMED;
            case 3:
                return OrderStatus.USED;
            case 4:
                return OrderStatus.CANCELLED;
            default:
                return null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
    }
}
