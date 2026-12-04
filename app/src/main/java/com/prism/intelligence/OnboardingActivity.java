package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OnboardingActivity extends Activity {
    private int page = 0;
    private final String[] titles = {"Beyond Communication", "Your World, Connected", "Intelligence Meets Connection"};
    private final String[] subtitles = {
        "Meet people and build meaningful connections.",
        "Share ideas, moments and experiences in one connected space.",
        "Discover a smarter digital experience, designed around you."
    };
    private final int[] backgrounds = {R.drawable.bg_space_one, R.drawable.bg_space_two, R.drawable.bg_space_three};
    private LinearLayout root, dots;
    private TextView title, subtitle, step;
    private Button next;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        build();
        render();
    }

    private void build() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(28), dp(64), dp(28), dp(34)); root.setGravity(Gravity.BOTTOM);
        setContentView(root);
        TextView brand = text("PRISM", 16, 0xFF74E9FF, true);
        root.addView(brand);
        View spacer = new View(this); root.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1));
        step = text("01 / 03", 12, 0xFF8EA9C5, true); root.addView(step);
        title = text("", 34, Color.WHITE, true); title.setPadding(0, dp(12), 0, dp(10)); root.addView(title);
        subtitle = text("", 16, 0xFFD2DCEB, false); root.addView(subtitle);
        dots = new LinearLayout(this); dots.setOrientation(LinearLayout.HORIZONTAL); dots.setPadding(0, dp(28), 0, dp(26)); root.addView(dots);
        LinearLayout actions = new LinearLayout(this); actions.setGravity(Gravity.CENTER_VERTICAL); root.addView(actions);
        Button skip = button("Skip"); actions.addView(skip, new LinearLayout.LayoutParams(0, dp(52), 1));
        next = button("Next"); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(52), 1); p.leftMargin = dp(12); actions.addView(next, p);
        skip.setOnClickListener(v -> finishOnboarding());
        next.setOnClickListener(v -> { if (page < 2) { page++; render(); } else finishOnboarding(); });
    }

    private void render() {
        root.setBackgroundResource(backgrounds[page]);
        title.setText(titles[page]); subtitle.setText(subtitles[page]);
        step.setText(String.format("%02d / 03", page + 1));
        next.setText(page == 2 ? "Get Started" : "Next");
        dots.removeAllViews();
        for (int i = 0; i < 3; i++) {
            View dot = new View(this);
            dot.setBackgroundColor(i == page ? 0xFF70E8FF : 0xFF496078);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(i == page ? 24 : 7), dp(7)); p.rightMargin = dp(7);
            dots.addView(dot, p);
        }
    }

    private void finishOnboarding() {
        getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE).edit().putBoolean("onboarding_done", true).apply();
        startActivity(new Intent(this, AuthActivity.class)); finish();
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView v = new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return v;
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setTextSize(15); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF176B89)); return b;
    }
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
}
