package com.example.sportsvenuebooking.view.booking;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.contract.BookingContract;
import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.presenter.BookingPresenter;
import com.example.sportsvenuebooking.repository.OrderRepository;
import com.example.sportsvenuebooking.repository.SessionRepository;
import com.example.sportsvenuebooking.repository.VenueRepository;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.order.OrderListActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class BookingActivity extends BaseActivity<BookingContract.Presenter>
        implements BookingContract.View {

    private String venueId;
    private String sessionId;

    private String selectedPaymentMethod = "微信支付";

    @Override
    protected BookingContract.Presenter createPresenter() {
        AppApplication app = AppApplication.getInstance();
        return new BookingPresenter(
                new VenueRepository(app.getDataSource()),
                new SessionRepository(app.getDataSource()),
                new OrderRepository(app.getDataSource()),
                app.getSessionManager()
        );
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_booking;
    }

    @Override
    protected void initViews() {
        // Activity is primarily dialog-based; no complex view bindings needed.
        // The base layout activity_booking provides a minimal ConstraintLayout container.
    }

    @Override
    protected void initData() {
        venueId = getIntent().getStringExtra("venueId");
        sessionId = getIntent().getStringExtra("sessionId");
        presenter.attachView(this);

        if (venueId == null || sessionId == null) {
            showToast("参数错误");
            finish();
            return;
        }

        showLoading();
        presenter.setBookingInfo(venueId, sessionId);
        presenter.checkConflict();
    }

    // --------------- BookingContract.View ---------------

    @Override
    public void showBookingConfirm(Venue venue, Session session) {
        hideLoading();

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.dialog_booking_confirm, null);

        TextView tvVenueName = sheetView.findViewById(R.id.tv_booking_venue_name);
        TextView tvVenueAddress = sheetView.findViewById(R.id.tv_booking_venue_address);
        TextView tvDate = sheetView.findViewById(R.id.tv_booking_date);
        TextView tvTime = sheetView.findViewById(R.id.tv_booking_time);
        TextView tvPrice = sheetView.findViewById(R.id.tv_booking_price);
        Button btnConfirm = sheetView.findViewById(R.id.btn_confirm_booking);

        if (tvVenueName != null) tvVenueName.setText(venue.getName());
        if (tvVenueAddress != null) tvVenueAddress.setText(venue.getAddress());
        if (tvDate != null) tvDate.setText(session.getDate());
        if (tvTime != null) tvTime.setText(session.getStartTime() + " - " + session.getEndTime());
        if (tvPrice != null) tvPrice.setText("¥" + String.format("%.2f", session.getPrice()));

        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    presenter.confirmBooking();
                }
            });
        }

        dialog.setContentView(sheetView);
        dialog.show();
    }

    @Override
    public void showBookingError(String message) {
        hideLoading();
        showToast(message);
        finish();
    }

    @Override
    public void showPaymentDialog(double amount) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("确认支付");

        View payView = LayoutInflater.from(this).inflate(R.layout.dialog_payment, null);
        RadioGroup rgPayment = payView.findViewById(R.id.rg_payment_method);
        RadioButton rbWechat = payView.findViewById(R.id.rb_wechat);
        RadioButton rbAlipay = payView.findViewById(R.id.rb_alipay);

        if (rbWechat != null && rgPayment != null) {
            rbWechat.setChecked(true);
            selectedPaymentMethod = "微信支付";

            rgPayment.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(RadioGroup group, int checkedId) {
                    if (checkedId == R.id.rb_wechat) {
                        selectedPaymentMethod = "微信支付";
                    } else if (checkedId == R.id.rb_alipay) {
                        selectedPaymentMethod = "支付宝";
                    }
                }
            });
        }

        // Show amount summary
        TextView tvAmount = payView.findViewById(R.id.tv_payment_amount);
        if (tvAmount != null) {
            tvAmount.setText("¥" + String.format("%.2f", amount));
        }

        builder.setView(payView);

        builder.setPositiveButton("确认支付", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                presenter.pay(selectedPaymentMethod);
            }
        });
        builder.setNegativeButton("取消", null);

        builder.create().show();
    }

    @Override
    public void onPaymentSuccess(String orderId) {
        showToast("预约成功");

        Intent intent = new Intent(this, OrderListActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onPaymentError(String message) {
        showToast(message);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.detachView();
    }
}
