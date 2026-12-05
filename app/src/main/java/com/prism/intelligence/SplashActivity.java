package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends Activity {

    private static final long SPLASH_DELAY_MS = 500L;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable navigationTask = () -> {

        if (isFinishing() || isDestroyed()) return;

        android.content.SharedPreferences prefs =
                getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE);

        boolean onboarded =
                prefs.getBoolean("onboarding_done", false);

        String access = prefs.getString(
                PrismConfig.ACCESS_TOKEN, "");

        String refresh = prefs.getString(
                PrismConfig.REFRESH_TOKEN, "");

        boolean loggedIn =
                access != null && !access.trim().isEmpty()
                && refresh != null && !refresh.trim().isEmpty();

        Class<?> destination;

        if (loggedIn) {
            destination = ComposeActivity.class;
        } else if (onboarded) {
            destination = AuthActivity.class;
        } else {
            destination = OnboardingActivity.class;
        }

        Intent intent = new Intent(
                SplashActivity.this, destination);

        startActivity(intent);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(0xFF070D1B);
        getWindow().setNavigationBarColor(0xFF070D1B);

        setContentView(R.layout.activity_splash);

        handler.postDelayed(navigationTask, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigationTask);
        super.onDestroy();
    }
}
