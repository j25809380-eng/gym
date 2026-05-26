package com.example.sportsvenuebooking.view;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sportsvenuebooking.contract.BaseView;

public abstract class BaseActivity<P> extends AppCompatActivity implements BaseView {

    protected P presenter;
    private View loadingOverlay;

    protected abstract P createPresenter();

    protected abstract int getLayoutResId();

    protected abstract void initViews();

    protected abstract void initData();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutResId());
        presenter = createPresenter();
        initViews();
        initData();
    }

    /**
     * Attach a programmatic loading overlay on top of the content.
     * Call once per Activity, typically after setContentView via initViews.
     */
    protected void setupLoadingOverlay() {
        android.view.ViewGroup root = findViewById(android.R.id.content);
        loadingOverlay = new FrameLayout(this);
        loadingOverlay.setBackgroundColor(0x80000000);
        loadingOverlay.setClickable(true); // block touches behind
        ProgressBar pb = new ProgressBar(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = android.view.Gravity.CENTER;
        ((FrameLayout) loadingOverlay).addView(pb, params);
        loadingOverlay.setVisibility(View.GONE);
        root.addView(loadingOverlay, new android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT));
    }

    @Override
    public void showLoading() {
        if (loadingOverlay == null) {
            setupLoadingOverlay();
        }
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void hideLoading() {
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(View.GONE);
        }
    }

    @Override
    public void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove overlay from parent to prevent leak
        if (loadingOverlay != null && loadingOverlay.getParent() != null) {
            ((android.view.ViewGroup) loadingOverlay.getParent()).removeView(loadingOverlay);
        }
        loadingOverlay = null;
    }
}
