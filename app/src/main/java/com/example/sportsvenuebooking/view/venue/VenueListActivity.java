package com.example.sportsvenuebooking.view.venue;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.contract.VenueListContract;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.presenter.VenueListPresenter;
import com.example.sportsvenuebooking.repository.LocalJsonDataSource;
import com.example.sportsvenuebooking.repository.VenueRepository;
import com.example.sportsvenuebooking.view.SwipeBackToHomeActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VenueListActivity extends SwipeBackToHomeActivity<VenueListContract.Presenter>
        implements VenueListContract.View {

    private static final long SEARCH_DEBOUNCE_MS = 400;

    private SwipeRefreshLayout srlVenueList;
    private EditText etSearch;
    private Button btnOpenMap;
    private ImageView ivLocation;
    private RecyclerView rvTypeFilter;
    private RecyclerView rvVenues;
    private TextView tvVenueSummary;
    private TextView tvSnapshotTotal;
    private TextView tvSnapshotOpen;
    private TextView tvSnapshotIndoor;

    private VenueAdapter venueAdapter;
    private TypeFilterAdapter typeFilterAdapter;
    private final List<Venue> venueList = new ArrayList<>();

    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable debounceRunnable;
    private TextWatcher searchTextWatcher;

    @Override
    protected VenueListContract.Presenter createPresenter() {
        LocalJsonDataSource dataSource = AppApplication.getInstance().getDataSource();
        return new VenueListPresenter(new VenueRepository(dataSource));
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_venue_list;
    }

    @Override
    protected void initViews() {
        srlVenueList = findViewById(R.id.srl_venue_list);
        etSearch = findViewById(R.id.et_search);
        btnOpenMap = findViewById(R.id.btn_open_map);
        ivLocation = findViewById(R.id.iv_location);
        rvTypeFilter = findViewById(R.id.rv_type_filter);
        rvVenues = findViewById(R.id.rv_venues);
        tvVenueSummary = findViewById(R.id.tv_venue_summary);
        tvSnapshotTotal = findViewById(R.id.tv_snapshot_total);
        tvSnapshotOpen = findViewById(R.id.tv_snapshot_open);
        tvSnapshotIndoor = findViewById(R.id.tv_snapshot_indoor);

        srlVenueList.setColorSchemeColors(
                getResources().getColor(R.color.colorPrimary, getTheme()),
                getResources().getColor(R.color.colorSecondary, getTheme()));
        srlVenueList.setOnRefreshListener(() -> presenter.loadVenues());

        StaggeredGridLayoutManager venueLayoutManager =
                new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        rvVenues.setLayoutManager(venueLayoutManager);
        rvVenues.setNestedScrollingEnabled(false);
        venueAdapter = new VenueAdapter(this, venueList);
        venueAdapter.setOnVenueClickListener(venue -> {
            Intent intent = new Intent(VenueListActivity.this, VenueDetailActivity.class);
            intent.putExtra("venueId", venue.getId());
            startActivity(intent);
        });
        rvVenues.setAdapter(venueAdapter);

        if (btnOpenMap != null) {
            btnOpenMap.setOnClickListener(v -> openMap());
        }
        if (ivLocation != null) {
            ivLocation.setOnClickListener(v -> openMap());
        }

        LinearLayoutManager filterLayoutManager =
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvTypeFilter.setLayoutManager(filterLayoutManager);
        rvTypeFilter.setNestedScrollingEnabled(false);
        typeFilterAdapter = new TypeFilterAdapter();
        typeFilterAdapter.setOnTypeFilterClickListener(type -> presenter.filterByType(type));
        rvTypeFilter.setAdapter(typeFilterAdapter);

        etSearch.addTextChangedListener(searchTextWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (debounceRunnable != null) {
                    debounceHandler.removeCallbacks(debounceRunnable);
                }
                debounceRunnable = () -> presenter.search(s.toString());
                debounceHandler.postDelayed(debounceRunnable, SEARCH_DEBOUNCE_MS);
            }
        });
    }

    @Override
    protected void initData() {
        presenter.attachView(this);
        presenter.loadVenues();
    }

    @Override
    public void showLoading() {
        super.showLoading();
        if (srlVenueList != null && !srlVenueList.isRefreshing()) {
            srlVenueList.setRefreshing(true);
        }
    }

    @Override
    public void hideLoading() {
        super.hideLoading();
        if (srlVenueList != null && srlVenueList.isRefreshing()) {
            srlVenueList.setRefreshing(false);
        }
    }

    @Override
    public void showVenues(List<Venue> venues) {
        venueList.clear();
        if (venues != null) {
            venueList.addAll(venues);
        }
        venueAdapter.notifyDataSetChanged();
        updateSummary();
        if (rvVenues != null) {
            rvVenues.post(() -> rvVenues.scrollToPosition(0));
        }
    }

    @Override
    public void showError(String message) {
        showToast(message);
        if (srlVenueList != null && srlVenueList.isRefreshing()) {
            srlVenueList.setRefreshing(false);
        }
    }

    private void updateSummary() {
        if (tvVenueSummary == null) {
            return;
        }

        int total = venueList.size();
        int openCount = 0;
        int indoorCount = 0;
        for (Venue venue : venueList) {
            if (venue == null) {
                continue;
            }
            if (isOpenNow(venue)) {
                openCount++;
            }
            if (isIndoorVenue(venue)) {
                indoorCount++;
            }
        }

        tvVenueSummary.setText(String.format(Locale.getDefault(),
                "共 %d 个场馆 · %d 个当前营业 · %d 个室内",
                total, openCount, indoorCount));

        if (tvSnapshotTotal != null) {
            tvSnapshotTotal.setText(String.valueOf(total));
        }
        if (tvSnapshotOpen != null) {
            tvSnapshotOpen.setText(String.valueOf(openCount));
        }
        if (tvSnapshotIndoor != null) {
            tvSnapshotIndoor.setText(String.valueOf(indoorCount));
        }
    }

    private boolean isOpenNow(Venue venue) {
        if (venue == null) {
            return false;
        }
        String openTime = venue.getOpenTime();
        String closeTime = venue.getCloseTime();
        return openTime != null && !openTime.isEmpty() && closeTime != null && !closeTime.isEmpty();
    }

    private boolean isIndoorVenue(Venue venue) {
        if (venue == null || venue.getType() == null) {
            return false;
        }
        VenueType type = venue.getType();
        switch (type) {
            case SWIMMING:
            case GYM:
            case YOGA:
            case BOXING:
            case CLIMBING:
            case SQUASH:
            case BILLIARDS:
            case TABLE_TENNIS:
                return true;
            default:
                return false;
        }
    }

    private void openMap() {
        Intent intent = new Intent(VenueListActivity.this, VenueMapActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (debounceRunnable != null) {
            debounceHandler.removeCallbacks(debounceRunnable);
        }
        if (searchTextWatcher != null && etSearch != null) {
            etSearch.removeTextChangedListener(searchTextWatcher);
        }
        if (rvVenues != null) {
            rvVenues.setAdapter(null);
        }
        if (rvTypeFilter != null) {
            rvTypeFilter.setAdapter(null);
        }
        presenter.detachView();
    }

    private static class TypeFilterAdapter extends RecyclerView.Adapter<TypeFilterAdapter.ChipVH> {

        private final List<TypeFilterItem> items;
        private int selectedPosition = 0;
        private OnTypeFilterClickListener listener;

        interface OnTypeFilterClickListener {
            void onTypeFilterClick(VenueType type);
        }

        TypeFilterAdapter() {
            items = new ArrayList<>();
            items.add(new TypeFilterItem("全部", null));
            for (VenueType type : VenueType.values()) {
                items.add(new TypeFilterItem(type.getDisplayName(), type));
            }
        }

        void setOnTypeFilterClickListener(OnTypeFilterClickListener listener) {
            this.listener = listener;
        }

        @NonNull
        @Override
        public ChipVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_type_chip, parent, false);
            return new ChipVH(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ChipVH holder, int position) {
            TypeFilterItem item = items.get(position);
            boolean isSelected = position == selectedPosition;
            holder.bind(item, isSelected);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ChipVH extends RecyclerView.ViewHolder {
            com.google.android.material.chip.Chip chip;

            ChipVH(@NonNull View itemView) {
                super(itemView);
                chip = itemView.findViewById(R.id.tv_chip_label);
            }

            void bind(TypeFilterItem item, boolean isSelected) {
                chip.setText(item.label);
                chip.setSelected(isSelected);
                chip.setChecked(isSelected);
                itemView.setOnClickListener(v -> {
                    int oldPos = selectedPosition;
                    int newPos = getBindingAdapterPosition();
                    if (newPos == RecyclerView.NO_POSITION) {
                        return;
                    }
                    selectedPosition = newPos;
                    notifyItemChanged(oldPos);
                    notifyItemChanged(selectedPosition);
                    if (listener != null) {
                        listener.onTypeFilterClick(item.type);
                    }
                });
            }
        }
    }

    private static class TypeFilterItem {
        final String label;
        final VenueType type;

        TypeFilterItem(String label, VenueType type) {
            this.label = label;
            this.type = type;
        }
    }
}
