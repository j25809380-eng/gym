package com.example.sportsvenuebooking.view.venue;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.webkit.WebViewAssetLoader;

import com.example.sportsvenuebooking.AppApplication;
import com.example.sportsvenuebooking.R;
import com.example.sportsvenuebooking.model.Venue;
import com.example.sportsvenuebooking.view.BaseActivity;

import java.util.List;
import java.util.Locale;

public class VenueMapActivity extends BaseActivity<Object> {

    public static final String EXTRA_VENUE_ID = "venueId";

    private static final int REQ_LOCATION = 1001;
    private static final String MAP_URL = "https://appassets.androidplatform.net/assets/map/venue_map.html";

    private WebView webView;
    private WebViewAssetLoader assetLoader;
    private TextView tvStatus;
    private TextView tvSelectedName;
    private TextView tvSelectedAddress;
    private TextView tvVenueCount;
    private Button btnOpenDetail;
    private Button btnRecenter;

    private LocationManager locationManager;
    private LocationListener locationListener;
    private Location lastLocation;
    private String selectedVenueId;
    private Venue selectedVenue;
    private int venueCount;

    @Override
    protected Object createPresenter() {
        return new Object();
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_venue_map;
    }

    @Override
    protected void initViews() {
        webView = findViewById(R.id.wv_map);
        tvStatus = findViewById(R.id.tv_map_status);
        tvSelectedName = findViewById(R.id.tv_map_selected_name);
        tvSelectedAddress = findViewById(R.id.tv_map_selected_address);
        tvVenueCount = findViewById(R.id.tv_map_venue_count);
        btnOpenDetail = findViewById(R.id.btn_map_open_detail);
        btnRecenter = findViewById(R.id.btn_map_recenter);

        btnOpenDetail.setEnabled(false);
        btnOpenDetail.setAlpha(0.45f);

        btnOpenDetail.setOnClickListener(v -> openSelectedVenueDetail());
        btnRecenter.setOnClickListener(v -> recenterToCurrentLocation());

        setupMap();
    }

    @Override
    protected void initData() {
        selectedVenueId = getIntent().getStringExtra(EXTRA_VENUE_ID);
        loadVenues();
        updateVenueCount();

        if (selectedVenueId != null) {
            updateSelectedVenue(findVenue(selectedVenueId));
        } else {
            tvSelectedName.setText(getString(R.string.map_selected_none));
            tvSelectedAddress.setText("");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
        startLocationUpdates();
    }

    @Override
    protected void onPause() {
        stopLocationUpdates();
        if (webView != null) {
            webView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        stopLocationUpdates();
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            if (hasLocationPermission()) {
                tvStatus.setText(R.string.map_status_ready);
                startLocationUpdates();
            } else {
                tvStatus.setText(R.string.map_status_no_permission);
            }
        }
    }

    private void setupMap() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebChromeClient(new WebChromeClient());
        assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                tvStatus.setText(R.string.map_status_loading);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                tvStatus.setText(R.string.map_status_ready);
                injectVenues();
                if (selectedVenueId != null) {
                    focusSelectedVenue();
                }
                if (lastLocation != null) {
                    pushLocationToMap(lastLocation);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                tvStatus.setText(R.string.map_status_load_failed);
            }
        });
        webView.addJavascriptInterface(new MapBridge(), "MapBridge");
        webView.loadUrl(MAP_URL);
    }

    private void loadVenues() {
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        venueCount = venues == null ? 0 : venues.size();
    }

    private void updateVenueCount() {
        tvVenueCount.setText(String.format(Locale.getDefault(), "%s %d", getString(R.string.map_venues_count), venueCount));
    }

    private void injectVenues() {
        if (webView == null) {
            return;
        }
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        StringBuilder json = new StringBuilder();
        json.append("[");
        if (venues != null) {
            boolean first = true;
            for (Venue venue : venues) {
                if (venue == null) {
                    continue;
                }
                if (!first) {
                    json.append(",");
                }
                first = false;
                json.append("{")
                        .append("\"id\":\"").append(escapeJson(venue.getId())).append("\",")
                        .append("\"name\":\"").append(escapeJson(venue.getName())).append("\",")
                        .append("\"type\":\"").append(escapeJson(venue.getType() != null ? venue.getType().name() : "")).append("\",")
                        .append("\"typeLabel\":\"").append(escapeJson(venue.getType() != null ? venue.getType().getDisplayName() : "")).append("\",")
                        .append("\"address\":\"").append(escapeJson(venue.getAddress())).append("\",")
                        .append("\"latitude\":").append(venue.getLatitude()).append(",")
                        .append("\"longitude\":").append(venue.getLongitude())
                        .append("}");
            }
        }
        json.append("]");
        webView.evaluateJavascript("window.setVenues(" + json + ");", null);
    }

    private void focusSelectedVenue() {
        if (selectedVenueId == null || webView == null) {
            return;
        }
        webView.evaluateJavascript("window.setSelectedVenue('" + escapeJs(selectedVenueId) + "');", null);
    }

    private void pushLocationToMap(Location location) {
        if (webView == null || location == null) {
            return;
        }
        String script = String.format(Locale.US,
                "window.updateUserLocation(%f,%f,%f,%s);",
                location.getLongitude(),
                location.getLatitude(),
                location.hasAccuracy() ? (double) location.getAccuracy() : 50d,
                String.valueOf(true));
        webView.evaluateJavascript(script, null);
    }

    private void recenterToCurrentLocation() {
        if (webView == null) {
            return;
        }
        webView.evaluateJavascript("window.recenterToVenueOrDefault();", null);
        if (lastLocation == null) {
            showToast(getString(R.string.map_status_no_fix));
        }
    }

    private void openSelectedVenueDetail() {
        if (selectedVenue == null) {
            showToast(getString(R.string.map_selected_none));
            return;
        }
        Intent intent = new Intent(this, VenueDetailActivity.class);
        intent.putExtra("venueId", selectedVenue.getId());
        startActivity(intent);
    }

    private void updateSelectedVenue(Venue venue) {
        selectedVenue = venue;
        if (venue == null) {
            tvSelectedName.setText(R.string.map_selected_none);
            tvSelectedAddress.setText("");
            btnOpenDetail.setEnabled(false);
            btnOpenDetail.setAlpha(0.45f);
            selectedVenueId = null;
            return;
        }

        selectedVenueId = venue.getId();
        tvSelectedName.setText(venue.getName());
        tvSelectedAddress.setText(venue.getAddress());
        btnOpenDetail.setEnabled(true);
        btnOpenDetail.setAlpha(1f);
    }

    private Venue findVenue(String venueId) {
        if (venueId == null) {
            return null;
        }
        List<Venue> venues = AppApplication.getInstance().getDataSource().getVenues();
        if (venues == null) {
            return null;
        }
        for (Venue venue : venues) {
            if (venue != null && venueId.equals(venue.getId())) {
                return venue;
            }
        }
        return null;
    }

    private void startLocationUpdates() {
        if (!hasLocationPermission()) {
            tvStatus.setText(R.string.map_status_no_permission);
            requestLocationPermission();
            return;
        }

        if (locationManager == null) {
            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        }
        if (locationManager == null) {
            tvStatus.setText(R.string.map_status_no_fix);
            return;
        }

        ensureLocationListener();

        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000L, 5f, locationListener);
            }
        } catch (SecurityException ignored) {
        }

        try {
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000L, 5f, locationListener);
            }
        } catch (SecurityException ignored) {
        }

        Location initial = getBestLastKnownLocation();
        if (initial != null) {
            deliverLocation(initial);
        } else {
            tvStatus.setText(R.string.map_status_no_fix);
        }
    }

    private void stopLocationUpdates() {
        if (locationManager != null && locationListener != null) {
            try {
                locationManager.removeUpdates(locationListener);
            } catch (SecurityException ignored) {
            }
        }
    }

    private void ensureLocationListener() {
        if (locationListener != null) {
            return;
        }
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                deliverLocation(location);
            }

            @Override
            public void onProviderEnabled(String provider) {
            }

            @Override
            public void onProviderDisabled(String provider) {
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }
        };
    }

    private void deliverLocation(Location location) {
        if (location == null) {
            return;
        }
        lastLocation = location;
        tvStatus.setText(R.string.map_status_ready);
        if (webView != null) {
            String script = String.format(Locale.US,
                    "window.updateUserLocation(%f,%f,%f,%s);",
                    location.getLongitude(),
                    location.getLatitude(),
                    location.hasAccuracy() ? (double) location.getAccuracy() : 50d,
                    String.valueOf(true));
            webView.evaluateJavascript(script, null);
        }
    }

    private Location getBestLastKnownLocation() {
        if (locationManager == null || !hasLocationPermission()) {
            return null;
        }
        Location best = null;
        String[] providers = new String[] {
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
        };
        for (String provider : providers) {
            try {
                Location location = locationManager.getLastKnownLocation(provider);
                if (location == null) {
                    continue;
                }
                if (best == null || location.getTime() > best.getTime()) {
                    best = location;
                }
            } catch (SecurityException ignored) {
            }
        }
        return best;
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(
                this,
                new String[] {
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                REQ_LOCATION);
    }

    private void updateSelectedVenueFromBridge(String venueId, String name, String typeLabel, String address) {
        Venue venue = findVenue(venueId);
        if (venue == null) {
            selectedVenue = null;
            tvSelectedName.setText(name != null && !name.isEmpty() ? name : getString(R.string.map_selected_none));
            tvSelectedAddress.setText(address != null ? address : "");
            btnOpenDetail.setEnabled(false);
            btnOpenDetail.setAlpha(0.45f);
            selectedVenueId = venueId;
            return;
        }
        updateSelectedVenue(venue);
    }

    private String escapeJs(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("'", "\\'");
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private final class MapBridge {
        @JavascriptInterface
        public void onVenueSelected(String venueId, String name, String typeLabel, String address) {
            runOnUiThread(() -> updateSelectedVenueFromBridge(venueId, name, typeLabel, address));
        }
    }
}
