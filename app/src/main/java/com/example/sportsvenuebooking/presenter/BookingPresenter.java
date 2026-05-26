package com.example.sportsvenuebooking.presenter;

import android.os.Handler;
import android.os.Looper;

import com.example.sportsvenuebooking.contract.BookingContract;
import com.example.sportsvenuebooking.data.SessionManager;
import com.example.sportsvenuebooking.model.Order;
import com.example.sportsvenuebooking.model.OrderStatus;
import com.example.sportsvenuebooking.model.PaymentMethod;
import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.User;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.repository.OrderRepository;
import com.example.sportsvenuebooking.repository.SessionRepository;
import com.example.sportsvenuebooking.repository.VenueRepository;
import com.example.sportsvenuebooking.utils.DateUtils;
import com.example.sportsvenuebooking.utils.OrderStateMachine;
import com.example.sportsvenuebooking.utils.SessionConflictChecker;

import java.util.List;

public class BookingPresenter extends BasePresenter<BookingContract.View>
        implements BookingContract.Presenter {

    private final VenueRepository venueRepo;
    private final SessionRepository sessionRepo;
    private final OrderRepository orderRepo;
    private final SessionManager sessionManager;

    private String venueId;
    private Session selectedSession;
    private Venue currentVenue;
    private Order pendingOrder;

    private boolean infoLoaded;
    private boolean conflictCheckRequested;

    public BookingPresenter(VenueRepository venueRepo, SessionRepository sessionRepo,
                            OrderRepository orderRepo, SessionManager sessionManager) {
        this.venueRepo = venueRepo;
        this.sessionRepo = sessionRepo;
        this.orderRepo = orderRepo;
        this.sessionManager = sessionManager;
        this.infoLoaded = false;
        this.conflictCheckRequested = false;
    }

    /**
     * Load venue and session info from repositories asynchronously.
     * Once both are loaded, if checkConflict() was already requested, it will be re-invoked.
     */
    public void setBookingInfo(String venueId, String sessionId) {
        this.venueId = venueId;
        this.infoLoaded = false;

        venueRepo.getVenueById(venueId, new VenueRepository.VenueCallback() {
            @Override
            public void onSuccess(Venue venue) {
                currentVenue = venue;
                sessionRepo.getSessionById(sessionId, new SessionRepository.SingleSessionCallback() {
                    @Override
                    public void onSuccess(Session session) {
                        selectedSession = session;
                        infoLoaded = true;
                        if (conflictCheckRequested) {
                            doCheckConflict();
                        }
                    }

                    @Override
                    public void onError(String message) {
                        if (isViewAttached()) {
                            view.showBookingError("场次加载失败: " + message);
                        }
                    }
                });
            }

            @Override
            public void onError(String message) {
                if (isViewAttached()) {
                    view.showBookingError("场馆加载失败: " + message);
                }
            }
        });
    }

    @Override
    public void checkConflict() {
        conflictCheckRequested = true;
        if (infoLoaded) {
            doCheckConflict();
        }
    }

    private void doCheckConflict() {
        conflictCheckRequested = false;

        if (selectedSession == null || currentVenue == null) {
            if (isViewAttached()) {
                view.showBookingError("预约信息加载失败");
            }
            return;
        }

        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            if (isViewAttached()) {
                view.showBookingError("请先登录");
            }
            return;
        }

        orderRepo.getUserOrders(currentUser.getId(), new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                String conflictMsg = SessionConflictChecker.check(selectedSession, orders);
                if (conflictMsg != null) {
                    if (isViewAttached()) {
                        view.showBookingError(conflictMsg);
                    }
                } else {
                    if (isViewAttached()) {
                        view.showBookingConfirm(currentVenue, selectedSession);
                    }
                }
            }
        });
    }

    @Override
    public void confirmBooking() {
        if (selectedSession == null || currentVenue == null) {
            if (isViewAttached()) {
                view.showToast("预约信息不完整");
            }
            return;
        }

        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            if (isViewAttached()) {
                view.showToast("请先登录");
            }
            return;
        }

        pendingOrder = new Order();
        pendingOrder.setUserId(currentUser.getId());
        pendingOrder.setSessionId(selectedSession.getId());
        pendingOrder.setVenueId(currentVenue.getId());
        pendingOrder.setVenueName(currentVenue.getName());
        pendingOrder.setVenueType(currentVenue.getType().getDisplayName());
        pendingOrder.setDate(selectedSession.getDate());
        pendingOrder.setStartTime(selectedSession.getStartTime());
        pendingOrder.setEndTime(selectedSession.getEndTime());
        pendingOrder.setAmount(selectedSession.getPrice());

        orderRepo.createOrder(pendingOrder);
        sessionRepo.bookSession(selectedSession.getId());

        if (isViewAttached()) {
            view.showPaymentDialog(pendingOrder.getAmount());
        }
    }

    @Override
    public void pay(String method) {
        if (pendingOrder == null) {
            if (isViewAttached()) {
                view.onPaymentError("订单不存在");
            }
            return;
        }

        PaymentMethod paymentMethod;
        if ("微信支付".equals(method)) {
            paymentMethod = PaymentMethod.WECHAT;
        } else if ("支付宝".equals(method)) {
            paymentMethod = PaymentMethod.ALIPAY;
        } else {
            if (isViewAttached()) {
                view.onPaymentError("不支持的支付方式");
            }
            return;
        }

        pendingOrder.setPaymentMethod(paymentMethod);

        boolean success = OrderStateMachine.transition(pendingOrder, OrderStateMachine.Action.PAY);
        if (!success) {
            if (isViewAttached()) {
                view.onPaymentError("订单状态异常，无法支付");
            }
            return;
        }

        boolean updated = orderRepo.updateOrderStatus(pendingOrder.getId(), OrderStatus.CONFIRMED);
        if (!updated) {
            if (isViewAttached()) {
                view.onPaymentError("订单保存失败，请稍后重试");
            }
            return;
        }

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isViewAttached()) {
                    view.onPaymentSuccess(pendingOrder.getId());
                }
            }
        }, 1500);
    }
}
