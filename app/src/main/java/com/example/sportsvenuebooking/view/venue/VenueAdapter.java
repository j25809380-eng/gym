package com.example.sportsvenuebooking.view.venue;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;
import com.example.sportsvenuebooking.utils.VenueImageResolver;
import com.google.android.flexbox.FlexboxLayout;

import java.util.List;
import java.util.Locale;

public class VenueAdapter extends RecyclerView.Adapter<VenueAdapter.VH> {

    private final Context context;
    private final List<Venue> venues;
    private OnVenueClickListener listener;

    public interface OnVenueClickListener {
        void onVenueClick(Venue venue);
    }

    public VenueAdapter(Context context, List<Venue> venues) {
        this.context = context;
        this.venues = venues;
    }

    public void setOnVenueClickListener(OnVenueClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_venue_card, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(venues.get(position));
    }

    @Override
    public int getItemCount() {
        return venues.size();
    }

    class VH extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName;
        TextView tvType;
        TextView tvAddress;
        TextView tvRatingScore;
        TextView tvOpenHours;
        TextView tvHotTag;
        TextView tvMetaHint;
        FlexboxLayout fblTags;

        VH(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_venue_image);
            tvName = itemView.findViewById(R.id.tv_venue_name);
            tvType = itemView.findViewById(R.id.tv_venue_type);
            tvAddress = itemView.findViewById(R.id.tv_venue_address);
            tvRatingScore = itemView.findViewById(R.id.tv_rating_score);
            tvOpenHours = itemView.findViewById(R.id.tv_open_hours);
            tvHotTag = itemView.findViewById(R.id.tv_subsidy_tag);
            tvMetaHint = itemView.findViewById(R.id.tv_meta_hint);
            fblTags = itemView.findViewById(R.id.fbl_tags);
        }

        void bind(Venue venue) {
            if (venue == null) {
                return;
            }

            tvName.setText(venue.getName());

            VenueType type = venue.getType();
            tvType.setText(type != null ? type.getDisplayName() : "场馆");
            tvAddress.setText(venue.getAddress());

            double score = buildScore(venue);
            tvRatingScore.setText(String.format(Locale.getDefault(), "%.1f  ·  %s",
                    score,
                    type != null ? type.getDisplayName() : "场馆"));

            String openTime = safeTime(venue.getOpenTime(), "08:00");
            String closeTime = safeTime(venue.getCloseTime(), "22:00");
            tvOpenHours.setText("今日营业 " + openTime + "-" + closeTime);

            tvHotTag.setVisibility(View.VISIBLE);
            tvHotTag.setText(isIndoorVenue(venue) ? "室内" : "热门");
            tvMetaHint.setText(buildMetaHint(venue));

            bindTags(venue);

            int resId = VenueImageResolver.resolveListPrimaryImageResId(context, venue);
            Glide.with(context)
                    .load(resId)
                    .placeholder(R.drawable.ic_venue_placeholder)
                    .into(ivImage);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVenueClick(venue);
                }
            });
        }

        private void bindTags(Venue venue) {
            fblTags.removeAllViews();
            if (venue == null || venue.getFacilities() == null || venue.getFacilities().isEmpty()) {
                return;
            }

            int count = 0;
            for (String facility : venue.getFacilities()) {
                if (TextUtils.isEmpty(facility)) {
                    continue;
                }
                TextView tag = (TextView) LayoutInflater.from(context)
                        .inflate(R.layout.item_type_chip, fblTags, false);
                tag.setText(facility.trim());
                tag.setBackgroundResource(R.drawable.bg_glass_chip);
                tag.setTextColor(Color.parseColor("#4E5B78"));
                fblTags.addView(tag);
                count++;
                if (count >= 3) {
                    break;
                }
            }
        }

        private String buildMetaHint(Venue venue) {
            int size = venue != null && venue.getFacilities() != null ? venue.getFacilities().size() : 0;
            if (size <= 0) {
                return "设施丰富";
            }
            return "设施标签最多展示 3 项，共 " + size + " 项";
        }

        private String safeTime(String value, String fallback) {
            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }
            return value.trim();
        }

        private double buildScore(Venue venue) {
            if (venue == null) {
                return 4.5;
            }
            int facilities = venue.getFacilities() != null ? venue.getFacilities().size() : 0;
            int seed = Math.abs((venue.getName() != null ? venue.getName() : "").hashCode());
            double score = 4.2 + ((seed % 7) * 0.1) + Math.min(facilities, 6) * 0.03;
            return Math.max(4.1, Math.min(score, 4.9));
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
    }
}
