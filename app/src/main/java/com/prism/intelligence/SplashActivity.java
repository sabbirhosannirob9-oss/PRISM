package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable navigationTask = () -> {
        if (isFinishing() || isDestroyed()) return;
        android.content.SharedPreferences prefs = getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE);
        boolean onboarded = prefs.getBoolean("onboarding_done", false);
        boolean demoMode = prefs.getBoolean("demo_mode", false);
        String access = PrismSecureStore.get(this, PrismConfig.ACCESS_TOKEN);
        String refresh = PrismSecureStore.get(this, PrismConfig.REFRESH_TOKEN);
        boolean loggedIn = access != null && !access.trim().isEmpty() && refresh != null && !refresh.trim().isEmpty();
        Class<?> destination = (demoMode || loggedIn) ? NativeMainActivity.class : (onboarded ? AuthActivity.class : OnboardingActivity.class);
        startActivity(new Intent(this, destination));
        finish();
    };
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF070D18);
        getWindow().setNavigationBarColor(0xFF070D18);
        setContentView(R.layout.activity_splash);
        handler.postDelayed(navigationTask, 350L);
    }
    @Override protected void onDestroy() { handler.removeCallbacks(navigationTask); super.onDestroy(); }
}