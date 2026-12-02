package com.example.manajemenperpustkaan;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

public class Splashscreen extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigateRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splashscreen);

        View brandContainer = findViewById(R.id.splashBrandContainer);
        if (brandContainer != null) {
            brandContainer.setAlpha(0f);
            brandContainer.setTranslationY(28f);
            brandContainer.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(650)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        navigateRunnable = () -> {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            String savedNim = prefs.getString("nim", "");

            DatabaseHelper dbHelper = new DatabaseHelper(Splashscreen.this);
            boolean hasValidSession = !savedNim.isEmpty() && dbHelper.getUser(savedNim) != null;

            Intent intent = new Intent(
                    Splashscreen.this,
                    hasValidSession ? MainActivity.class : Login.class
            );
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        };
        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (navigateRunnable != null) {
            handler.removeCallbacks(navigateRunnable);
        }
    }
}
