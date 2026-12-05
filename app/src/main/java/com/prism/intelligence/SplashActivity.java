package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends Activity {
    @Override protected void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(0xFF070D1B);getWindow().setNavigationBarColor(0xFF070D1B);setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(()->{if(isFinishing())return;boolean onboarded=getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).getBoolean("onboarding_done",false);String access=getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).getString(PrismConfig.ACCESS_TOKEN,"");String refresh=getSharedPreferences(PrismConfig.PREFS,MODE_PRIVATE).getString(PrismConfig.REFRESH_TOKEN,"");Intent next=new Intent(this,(!access.isEmpty()&&!refresh.isEmpty())?MainActivity.class:(onboarded?AuthActivity.class:OnboardingActivity.class));startActivity(next);finish();},500);
    }
}
