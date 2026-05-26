package com.example.sportsvenuebooking.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;

import androidx.annotation.Nullable;

import com.example.sportsvenuebooking.view.home.HomeActivity;

/**
 * Base activity that lets the user swipe back to Home from module pages.
 * The gesture is intentionally edge-based to avoid interfering with scrolling lists.
 */
public abstract class SwipeBackToHomeActivity<P> extends BaseActivity<P> {

    private static final int EDGE_SWIPE_THRESHOLD_DP = 24;
    private static final int MIN_SWIPE_DISTANCE_DP = 96;

    private float touchDownX;
    private float touchDownY;
    private boolean edgeSwipeCandidate;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchDownX = ev.getX();
                touchDownY = ev.getY();
                edgeSwipeCandidate = touchDownX <= dp(EDGE_SWIPE_THRESHOLD_DP);
                break;
            case MotionEvent.ACTION_UP:
                if (edgeSwipeCandidate) {
                    float dx = ev.getX() - touchDownX;
                    float dy = Math.abs(ev.getY() - touchDownY);
                    if (dx > dp(MIN_SWIPE_DISTANCE_DP) && dx > dy * 1.2f) {
                        goHome();
                        return true;
                    }
                }
                edgeSwipeCandidate = false;
                break;
            case MotionEvent.ACTION_CANCEL:
                edgeSwipeCandidate = false;
                break;
        }
        return super.dispatchTouchEvent(ev);
    }

    protected void goHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
