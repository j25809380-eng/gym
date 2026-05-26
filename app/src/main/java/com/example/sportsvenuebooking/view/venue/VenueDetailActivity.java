package com.example.sportsvenuebooking.view.venue;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.contract.VenueDetailContract;
import com.example.sportsvenuebooking.model.Session;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.presenter.VenueDetailPresenter;
import com.example.sportsvenuebooking.repository.LocalJsonDataSource;
import com.example.sportsvenuebooking.repository.SessionRepository;
import com.example.sportsvenuebooking.repository.VenueRepository;
import com.example.sportsvenuebooking.utils.DateUtils;
import com.example.sportsvenuebooking.utils.VenueImageResolver;
import com.example.sportsvenuebooking.view.BaseActivity;
import com.example.sportsvenuebooking.view.booking.BookingActivity;

import java.util.ArrayList;
import java.util.List;

public class VenueDetailActivity extends BaseActivity<VenueDetailPresenter>
        implements VenueDetailContract.View {


    private interface OnDateClickListener { void onDateClick(String date, int position); }
    private interface OnSessionClickListener { void onSessionClick(Session session); }
    private ViewPager2 vpImages;
    private LinearLayout llDots;
    private TextView tvVenueName;
    private TextView tvVenueType;
    private TextView tvVenueAddress;
    private TextView tvVenueDescription;
    private TextView tvVenueFacilities;
    private View llVenueAddressRow;
    private RecyclerView rvDates;
    private RecyclerView rvSessions;
    private Button btnBook;

    private ImagePagerAdapter imagePagerAdapter;
    private DateAdapter dateAdapter;
    private SessionAdapter sessionAdapter;
    private ViewPager2.OnPageChangeCallback pageChangeCallback;  // retained for cleanup

    private final List<String> dateList = new ArrayList<>();
    private final List<Session> sessionList = new ArrayList<>();

    private int selectedDatePosition = 0;
    private Session selectedSession;
    private Venue currentVenue;

    @Override
    protected VenueDetailPresenter createPresenter() {
        LocalJsonDataSource dataSource = AppApplication.getInstance().getDataSource();
        return new VenueDetailPresenter(
                new VenueRepository(dataSource),
                new SessionRepository(dataSource));
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_venue_detail;
    }

    @Override
    protected void initViews() {
        vpImages = findViewById(R.id.vp_images);
        llDots = findViewById(R.id.ll_dots);
        tvVenueName = findViewById(R.id.tv_venue_name);
        tvVenueType = findViewById(R.id.tv_venue_type);
        llVenueAddressRow = findViewById(R.id.ll_venue_address_row);
        tvVenueAddress = findViewById(R.id.tv_venue_address);
        tvVenueDescription = findViewById(R.id.tv_venue_description);
        tvVenueFacilities = findViewById(R.id.tv_venue_facilities);
        rvDates = findViewById(R.id.rv_dates);
        rvSessions = findViewById(R.id.rv_sessions);
        btnBook = findViewById(R.id.btn_book);

        if (llVenueAddressRow != null) {
            llVenueAddressRow.setOnClickListener(v -> openVenueMap());
        }

        // Image ViewPager2
        imagePagerAdapter = new ImagePagerAdapter();
        vpImages.setAdapter(imagePagerAdapter);
        pageChangeCallback = new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position);
            }
        };
        vpImages.registerOnPageChangeCallback(pageChangeCallback);

        // Dates RecyclerView (horizontal)
        LinearLayoutManager dateLayoutManager =
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvDates.setLayoutManager(dateLayoutManager);
        dateAdapter = new DateAdapter();
        dateAdapter.setOnDateClickListener((date, position) -> {
            selectedDatePosition = position;
            selectedSession = null;
            dateAdapter.setSelectedPosition(position);
            presenter.onDateSelected(date);
        });
        rvDates.setAdapter(dateAdapter);

        // Sessions RecyclerView (2-column grid)
        GridLayoutManager sessionLayoutManager = new GridLayoutManager(this, 2);
        rvSessions.setLayoutManager(sessionLayoutManager);
        sessionAdapter = new SessionAdapter();
        sessionAdapter.setOnSessionClickListener(session -> {
            selectedSession = session;
            sessionAdapter.setSelectedSessionId(session.getId());
            presenter.onSessionSelected(session);
        });
        rvSessions.setAdapter(sessionAdapter);

        // Booking button
        btnBook.setOnClickListener(v -> {
            if (selectedSession == null) {
                showToast("请先选择场次");
                return;
            }
            // Navigate to BookingActivity
            Intent intent = new Intent(VenueDetailActivity.this, BookingActivity.class);
            Venue venue = presenter.getCurrentVenue();
            if (venue != null) {
                intent.putExtra("venueId", venue.getId());
                intent.putExtra("venueName", venue.getName());
            }
            intent.putExtra("sessionId", selectedSession.getId());
            intent.putExtra("sessionDate", presenter.getSelectedDate());
            intent.putExtra("sessionTime",
                    selectedSession.getStartTime() + " - " + selectedSession.getEndTime());
            intent.putExtra("price", selectedSession.getPrice());
            startActivity(intent);
        });
    }

    @Override
    protected void initData() {
        String venueId = getIntent().getStringExtra("venueId");
        presenter.attachView(this);
        presenter.loadVenueDetail(venueId);
    }

    // ===================== VenueDetailContract.View =====================

    @Override
    public void showVenueDetail(Venue venue) {
        currentVenue = venue;
        tvVenueName.setText(venue.getName());
        if (venue.getType() != null) {
            tvVenueType.setText(venue.getType().getDisplayName());
        }
        tvVenueAddress.setText(venue.getAddress());
        tvVenueDescription.setText(venue.getDescription());

        // Facilities
        List<String> facilities = venue.getFacilities();
        if (facilities != null && !facilities.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < facilities.size(); i++) {
                if (i > 0) sb.append("  |  ");
                sb.append(facilities.get(i));
            }
            tvVenueFacilities.setText(sb.toString());
        }

        // Images for ViewPager2
        List<String> resolvedImages = VenueImageResolver.resolveImageNames(venue);
        imagePagerAdapter.setImages(resolvedImages);
        buildDots(resolvedImages.size());
    }

    @Override
    public void showSessions(List<Session> sessions) {
        sessionList.clear();
        sessionList.addAll(sessions);
        sessionAdapter.setSessions(sessions);
    }

    @Override
    public void showDates(List<String> dates) {
        dateList.clear();
        dateList.addAll(dates);
        dateAdapter.setDates(dates, selectedDatePosition);
    }

    @Override
    public void onBookingSuccess(String orderId) {
        showToast("预约成功，订单号：" + orderId);
    }

    @Override
    public void showBookingError(String message) {
        showToast(message);
    }

    // ===================== Dot Indicator =====================

    private void buildDots(int count) {
        llDots.removeAllViews();
        if (count <= 1) return;

        int dotSize = (int) (8 * getResources().getDisplayMetrics().density);
        int dotMargin = (int) (4 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < count; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dotSize, dotSize);
            params.setMargins(dotMargin, 0, dotMargin, 0);
            params.gravity = Gravity.CENTER_VERTICAL;
            dot.setLayoutParams(params);
            dot.setBackgroundResource(R.drawable.bg_dot_indicator);
            dot.setSelected(i == 0);
            llDots.addView(dot);
        }
    }

    private void updateDots(int position) {
        for (int i = 0; i < llDots.getChildCount(); i++) {
            View dot = llDots.getChildAt(i);
            dot.setSelected(i == position);
        }
    }

    private void openVenueMap() {
        if (currentVenue == null) {
            return;
        }
        Intent intent = new Intent(this, VenueMapActivity.class);
        intent.putExtra(VenueMapActivity.EXTRA_VENUE_ID, currentVenue.getId());
        startActivity(intent);
    }

    // ===================== Inner Adapters =====================

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pageChangeCallback != null) {
            vpImages.unregisterOnPageChangeCallback(pageChangeCallback);
        }
        presenter.detachView();
    }

    /**
     * ViewPager2 adapter for venue images loaded from drawable resources.
     */
    private class ImagePagerAdapter extends RecyclerView.Adapter<ImagePagerAdapter.ImageVH> {

        private List<String> imageNames = new ArrayList<>();

        void setImages(List<String> imageNames) {
            this.imageNames = (imageNames != null) ? imageNames : new ArrayList<>();
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ImageVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ImageView imageView = new ImageView(parent.getContext());
            imageView.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return new ImageVH(imageView);
        }

        @Override
        public void onBindViewHolder(@NonNull ImageVH holder, int position) {
            String imageName = imageNames.get(position);
            int resId = getResources().getIdentifier(
                    imageName, "drawable", getPackageName());
            if (resId != 0) {
                holder.imageView.setImageResource(resId);
            } else {
                holder.imageView.setImageResource(android.R.color.darker_gray);
            }
        }

        @Override
        public int getItemCount() {
            return imageNames.size();
        }

        class ImageVH extends RecyclerView.ViewHolder {
            ImageView imageView;

            ImageVH(@NonNull View itemView) {
                super(itemView);
                imageView = (ImageView) itemView;
            }
        }
    }

    /**
     * Horizontal date picker showing 7 days. First date selected by default.
     */
    private class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateVH> {

        private final List<String> dates = new ArrayList<>();
        private int selectedPosition = 0;
        private OnDateClickListener listener;


        void setDates(List<String> dates, int selectedPosition) {
            this.dates.clear();
            this.dates.addAll(dates);
            this.selectedPosition = selectedPosition;
            notifyDataSetChanged();
        }

        void setSelectedPosition(int position) {
            int oldPos = this.selectedPosition;
            this.selectedPosition = position;
            notifyItemChanged(oldPos);
            notifyItemChanged(position);
        }

        void setOnDateClickListener(OnDateClickListener listener) {
            this.listener = listener;
        }

        @NonNull
        @Override
        public DateVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_date, parent, false);
            return new DateVH(view);
        }

        @Override
        public void onBindViewHolder(@NonNull DateVH holder, int position) {
            String date = dates.get(position);
            String formatted = DateUtils.formatDate(date);
            boolean isSelected = (position == selectedPosition);
            holder.bind(formatted, isSelected);
        }

        @Override
        public int getItemCount() {
            return dates.size();
        }

        class DateVH extends RecyclerView.ViewHolder {
            TextView tvDate;

            DateVH(@NonNull View itemView) {
                super(itemView);
                tvDate = itemView.findViewById(R.id.tv_date);
            }

            void bind(String formatted, boolean isSelected) {
                tvDate.setText(formatted);
                tvDate.setSelected(isSelected);
                tvDate.setTextColor(isSelected
                        ? Color.WHITE
                        : Color.parseColor("#222222"));
                itemView.setOnClickListener(v -> {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION && listener != null) {
                        listener.onDateClick(dates.get(pos), pos);
                    }
                });
            }
        }
    }

    /**
     * Grid adapter for time sessions.
     * States: AVAILABLE=clickable, FULL=gray disabled, SELECTED=highlighted.
     */
    private class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionVH> {

        private final List<Session> sessions = new ArrayList<>();
        private String selectedSessionId;
        private OnSessionClickListener listener;


        void setSessions(List<Session> sessions) {
            this.sessions.clear();
            if (sessions != null) {
                this.sessions.addAll(sessions);
            }
            this.selectedSessionId = null;
            notifyDataSetChanged();
        }

        void setSelectedSessionId(String sessionId) {
            String oldId = this.selectedSessionId;
            this.selectedSessionId = sessionId;

            // Refresh only the affected items
            for (int i = 0; i < sessions.size(); i++) {
                String id = sessions.get(i).getId();
                if (id.equals(sessionId) || id.equals(oldId)) {
                    notifyItemChanged(i);
                }
            }
        }

        void setOnSessionClickListener(OnSessionClickListener listener) {
            this.listener = listener;
        }

        @NonNull
        @Override
        public SessionVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_session, parent, false);
            return new SessionVH(view);
        }

        @Override
        public void onBindViewHolder(@NonNull SessionVH holder, int position) {
            Session session = sessions.get(position);
            boolean isSelected = session.getId().equals(selectedSessionId);
            holder.bind(session, isSelected);
        }

        @Override
        public int getItemCount() {
            return sessions.size();
        }

        class SessionVH extends RecyclerView.ViewHolder {
            TextView tvTime;
            TextView tvPrice;
            TextView tvRemaining;

            SessionVH(@NonNull View itemView) {
                super(itemView);
                tvTime = itemView.findViewById(R.id.tv_session_time);
                tvPrice = itemView.findViewById(R.id.tv_session_price);
                tvRemaining = itemView.findViewById(R.id.tv_session_remaining);
            }

            void bind(Session session, boolean isSelected) {
                String time = session.getStartTime() + " - " + session.getEndTime();
                tvTime.setText(time);
                tvPrice.setText("¥" + (int) session.getPrice());

                int remaining = session.getTotalCount() - session.getBookedCount();
                tvRemaining.setText("剩" + remaining + "位");

                boolean isFull = session.isFull() || "FULL".equals(session.getStatus());

                if (isSelected) {
                    itemView.setBackgroundResource(R.drawable.bg_session_selected);
                    itemView.setClickable(false);
                    tvTime.setTextColor(Color.WHITE);
                    tvPrice.setTextColor(Color.WHITE);
                    tvRemaining.setTextColor(Color.WHITE);
                } else if (isFull) {
                    itemView.setBackgroundResource(R.drawable.bg_session_full);
                    itemView.setClickable(false);
                    tvTime.setTextColor(Color.GRAY);
                    tvPrice.setTextColor(Color.GRAY);
                    tvRemaining.setTextColor(Color.GRAY);
                } else {
                    itemView.setBackgroundResource(R.drawable.bg_session_normal);
                    itemView.setClickable(true);
                    tvTime.setTextColor(Color.BLACK);
                    tvPrice.setTextColor(Color.parseColor("#FF6B35"));
                    tvRemaining.setTextColor(Color.parseColor("#666666"));
                }

                itemView.setOnClickListener(v -> {
                    if (!isFull && listener != null) {
                        listener.onSessionClick(session);
                    }
                });
            }
        }
    }
}
