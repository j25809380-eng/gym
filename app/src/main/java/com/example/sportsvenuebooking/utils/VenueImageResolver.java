package com.example.sportsvenuebooking.utils;

import android.content.Context;

import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.model.VenueType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resolve venue artwork from the venue name first, then fall back to type or cached images.
 * Detail pages keep the JSON image order, while list cards use a more recognizable preview.
 */
public final class VenueImageResolver {

    private VenueImageResolver() {
    }

    public static List<String> resolveImageNames(Venue venue) {
        if (venue == null) {
            return Collections.emptyList();
        }

        if (venue.getImages() != null && !venue.getImages().isEmpty()) {
            return venue.getImages();
        }

        String baseName = resolveBaseName(venue.getName(), venue.getType());
        if (baseName != null) {
            return buildImagePair(baseName);
        }

        return Collections.emptyList();
    }

    /**
     * Resolve the best image order for venue list cards.
     *
     * We prefer the more explicit artwork first so the card cover reads clearly at a glance.
     */
    public static List<String> resolveListImageNames(Venue venue) {
        return resolveImageNames(venue);
    }

    public static int resolvePrimaryImageResId(Context context, Venue venue) {
        List<String> imageNames = resolveImageNames(venue);
        for (String imageName : imageNames) {
            int resId = context.getResources().getIdentifier(
                    imageName, "drawable", context.getPackageName());
            if (resId != 0) {
                return resId;
            }
        }
        return R.drawable.ic_venue_placeholder;
    }

    public static int resolveListPrimaryImageResId(Context context, Venue venue) {
        List<String> imageNames = resolveListImageNames(venue);
        for (String imageName : imageNames) {
            int resId = context.getResources().getIdentifier(
                    imageName, "drawable", context.getPackageName());
            if (resId != 0) {
                return resId;
            }
        }
        return R.drawable.ic_venue_placeholder;
    }

    private static List<String> buildImagePair(String baseName) {
        List<String> images = new ArrayList<>(2);
        images.add(baseName);
        images.add(baseName + "_alt");
        return images;
    }

    private static String resolveBaseName(String venueName, VenueType type) {
        if (venueName != null) {
            if (venueName.contains("篮球")) return "venue_basketball";
            if (venueName.contains("足球")) return "venue_football";
            if (venueName.contains("羽毛球")) return "venue_badminton";
            if (venueName.contains("游泳")) return "venue_swimming";
            if (venueName.contains("网球")) return "venue_tennis";
            if (venueName.contains("乒乓球")) return "venue_table_tennis";
            if (venueName.contains("健身")) return "venue_gym";
            if (venueName.contains("排球")) return "venue_volleyball";
            if (venueName.contains("瑜伽")) return "venue_yoga";
            if (venueName.contains("拳击")) return "venue_boxing";
            if (venueName.contains("攀岩")) return "venue_climbing";
            if (venueName.contains("壁球")) return "venue_squash";
            if (venueName.contains("台球")) return "venue_billiards";
            if (venueName.contains("滑冰")) return "venue_skating";
            if (venueName.contains("射箭")) return "venue_archery";
        }

        if (type == null) {
            return null;
        }

        switch (type) {
            case BASKETBALL:
                return "venue_basketball";
            case FOOTBALL:
                return "venue_football";
            case BADMINTON:
                return "venue_badminton";
            case SWIMMING:
                return "venue_swimming";
            case TENNIS:
                return "venue_tennis";
            case TABLE_TENNIS:
                return "venue_table_tennis";
            case GYM:
                return "venue_gym";
            case VOLLEYBALL:
                return "venue_volleyball";
            case YOGA:
                return "venue_yoga";
            case BOXING:
                return "venue_boxing";
            case CLIMBING:
                return "venue_climbing";
            case SQUASH:
                return "venue_squash";
            case BILLIARDS:
                return "venue_billiards";
            case SKATING:
                return "venue_skating";
            case ARCHERY:
                return "venue_archery";
            default:
                return null;
        }
    }
}
