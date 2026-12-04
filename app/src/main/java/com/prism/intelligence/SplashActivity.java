package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF070D1B);
        getWindow().setNavigationBarColor(0xFF070D1B);
        setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean onboarded = getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE).getBoolean("onboarding_done", false);
            boolean signedIn = !getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE).getString(PrismConfig.ACCESS_TOKEN, "").isEmpty();
            Intent next = new Intent(this, signedIn ? MainActivity.class : (onboarded ? AuthActivity.class : OnboardingActivity.class));
            startActivity(next);
            finish();
        }, 650);
    }
}
