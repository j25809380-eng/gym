package com.example.sportsvenuebooking.view;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sportsvenuebooking.view.home.HomeActivity;

/**
 * Compatibility entry point that immediately forwards to the real home screen.
 * The app now lands on HomeActivity directly for regular users.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
