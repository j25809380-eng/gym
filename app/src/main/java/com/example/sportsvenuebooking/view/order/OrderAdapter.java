package com.example.sportsvenuebooking.view.order;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.utils.VenueImageResolver;

import java.util.ArrayList;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final Context context;
    private final List<Order> orders;
    private OnOrderActionListener actionListener;

    public interface OnOrderActionListener {
        void onPayClick(String orderId);
        void onCancelClick(String orderId);
        void onRefundClick(String orderId);
        void onConfirmUseClick(String orderId);
        void onReviewClick(String orderId);
    }

    public OrderAdapter(Context context) {
        this.context = context;
        this.orders = new ArrayList<>();
    }

    public void setOnActionListener(OnOrderActionListener listener) {
        this.actionListener = listener;
    }

    public void setOrders(List<Order> orders) {
        this.orders.clear();
        if (orders != null) {
            this.orders.addAll(orders);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivThumbnail;
        private final TextView tvVenueName;
        private final TextView tvVenueType;
        private final TextView tvDate;
        private final TextView tvTimeSlot;
        private final TextView tvAmount;
        private final TextView tvStatus;
        private final Button btnAction1;
        private final Button btnAction2;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.iv_order_thumbnail);
            tvVenueName = itemView.findViewById(R.id.tv_order_venue_name);
            tvVenueType = itemView.findViewById(R.id.tv_order_venue_type);
            tvDate = itemView.findViewById(R.id.tv_order_date);
            tvTimeSlot = itemView.findViewById(R.id.tv_order_time);
            tvAmount = itemView.findViewById(R.id.tv_order_amount);
            tvStatus = itemView.findViewById(R.id.tv_order_status);
            btnAction1 = itemView.findViewById(R.id.btn_order_action1);
            btnAction2 = itemView.findViewById(R.id.btn_order_action2);
        }

        void bind(Order order) {
            if (ivThumbnail != null) {
                int resId = resolveVenueImage(order);
                if (resId != 0) {
                    ivThumbnail.setImageResource(resId);
                } else {
                    ivThumbnail.setImageResource(R.drawable.placeholder_venue_small);
                }
            }

            if (tvVenueName != null) tvVenueName.setText(order.getVenueName());
            if (tvVenueType != null) tvVenueType.setText(order.getVenueType());
            if (tvDate != null) tvDate.setText(order.getDate());
            if (tvTimeSlot != null) tvTimeSlot.setText(order.getStartTime() + " - " + order.getEndTime());
            if (tvAmount != null) tvAmount.setText("￥" + String.format("%.2f", order.getAmount()));

            if (tvStatus != null) {
                OrderStatus status = order.getStatus();
                tvStatus.setText(status.getDisplayName());
                tvStatus.setTextColor(getStatusColor(status));
                tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, android.R.color.white)));
            }

            updateActionButtons(order);
        }

        private int resolveVenueImage(Order order) {
            List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
            if (venues != null) {
                for (Venue venue : venues) {
                    if (venue != null && venue.getId().equals(order.getVenueId())) {
                        return VenueImageResolver.resolvePrimaryImageResId(context, venue);
                    }
                }
            }
            return R.drawable.ic_venue_placeholder;
        }

        private void updateActionButtons(Order order) {
            if (btnAction1 != null) btnAction1.setVisibility(View.GONE);
            if (btnAction2 != null) btnAction2.setVisibility(View.GONE);

            OrderStatus status = order.getStatus();
            final String orderId = order.getId();

            if (status == OrderStatus.PENDING) {
                showAction1("去支付", orderId, v -> {
                    if (actionListener != null) actionListener.onPayClick(orderId);
                });
                showAction2("取消", orderId, true, v -> {
                    if (actionListener != null) actionListener.onCancelClick(orderId);
                });
            } else if (status == OrderStatus.CONFIRMED) {
                showAction1("已使用", orderId, v -> {
                    if (actionListener != null) actionListener.onConfirmUseClick(orderId);
                });
                showAction2("取消订单", orderId, true, v -> {
                    if (actionListener != null) actionListener.onCancelClick(orderId);
                });
            } else if (status == OrderStatus.USED) {
                showAction1("去评价", orderId, v -> {
                    if (actionListener != null) actionListener.onReviewClick(orderId);
                });
            }
        }

        private void showAction1(String text, String orderId, View.OnClickListener listener) {
            if (btnAction1 == null) return;
            btnAction1.setText(text);
            btnAction1.setVisibility(View.VISIBLE);
            btnAction1.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.colorPrimary)));
            btnAction1.setOnClickListener(listener);
        }

        private void showAction2(String text, String orderId, boolean danger, View.OnClickListener listener) {
            if (btnAction2 == null) return;
            btnAction2.setText(text);
            btnAction2.setVisibility(View.VISIBLE);
            btnAction2.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, danger ? android.R.color.holo_red_dark : R.color.colorPrimary)));
            btnAction2.setOnClickListener(listener);
        }

        private int getStatusColor(OrderStatus status) {
            switch (status) {
                case PENDING:
                    return ContextCompat.getColor(context, android.R.color.holo_orange_dark);
                case CONFIRMED:
                    return ContextCompat.getColor(context, android.R.color.holo_blue_dark);
                case USED:
                    return ContextCompat.getColor(context, android.R.color.holo_green_dark);
                case CANCELLED:
                    return ContextCompat.getColor(context, android.R.color.darker_gray);
                case REFUNDING:
                    return ContextCompat.getColor(context, android.R.color.holo_orange_light);
                case REFUNDED:
                    return ContextCompat.getColor(context, android.R.color.holo_red_dark);
                default:
                    return ContextCompat.getColor(context, android.R.color.primary_text_dark);
            }
        }
    }
}
