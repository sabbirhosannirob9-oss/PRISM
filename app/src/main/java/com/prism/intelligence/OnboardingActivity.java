package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OnboardingActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final int[] images = {R.drawable.image1, R.drawable.image2, R.drawable.image3};
    private final String[] titles = {
        "A New Way to Connect",
        "Discover Your Community",
        "Make Every Connection Count"
    };
    private final String[] descriptions = {
        "Build meaningful relationships through thoughtful conversations and shared moments.",
        "Find active people, explore ideas and connect with a community that feels right.",
        "Share your perspective, stay close to friends and shape your own digital space."
    };
    private int page = 0;
    private ImageView background;
    private TextView title, description, counter;
    private LinearLayout indicators;
    private boolean leaving = false;
    private final Runnable autoSlide = new Runnable() {
        @Override public void run() {
            if (leaving || isFinishing()) return;
            page = (page + 1) % images.length;
            render(true);
            handler.postDelayed(this, 4200);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.rgb(5, 10, 20));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        build();
        render(false);
        handler.postDelayed(autoSlide, 4200);
    }

    private void build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(5, 10, 20));
        setContentView(root);

        background = new ImageView(this);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(background, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        GradientDrawable overlay = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x30030A16, 0x5A06101E, 0xF5070D1B});
        shade.setBackground(overlay);
        root.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(26), dp(58), dp(26), dp(28));
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        root.addView(content, cp);

        TextView brand = text("PRISM", 17, 0xFF70E8FF, true);
        content.addView(brand);
        TextView tagline = text("CONNECT BEYOND COMMUNICATION", 10, 0xFFB9C8D8, true);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-1, -2);
        tl.topMargin = dp(5);
        content.addView(tagline, tl);

        counter = text("01 / 03", 11, 0xFFB5C7DA, true);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, -2);
        cl.topMargin = dp(34);
        content.addView(counter, cl);

        title = text("", 31, Color.WHITE, true);
        LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-1, -2);
        hl.topMargin = dp(10);
        content.addView(title, hl);

        description = text("", 15, 0xFFE0E8F1, false);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(-1, -2);
        dl.topMargin = dp(10);
        content.addView(description, dl);

        indicators = new LinearLayout(this);
        indicators.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(-1, dp(28));
        il.topMargin = dp(15);
        content.addView(indicators, il);

        Button start = new Button(this);
        start.setText("Get Started");
        start.setAllCaps(false);
        start.setTextSize(15);
        start.setTypeface(null, Typeface.BOLD);
        start.setTextColor(Color.WHITE);
        start.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF087FA0));
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-1, dp(54));
        bl.topMargin = dp(10);
        content.addView(start, bl);
        start.setOnClickListener(v -> finishOnboarding());
    }

    private void render(boolean animate) {
        background.setImageResource(images[page]);
        if (animate) {
            background.setAlpha(.55f);
            background.animate().alpha(1f).setDuration(650).start();
        }
        counter.setText(String.format(java.util.Locale.US, "%02d / 03", page + 1));
        title.setText(titles[page]);
        description.setText(descriptions[page]);
        indicators.removeAllViews();
        for (int i = 0; i < images.length; i++) {
            View dot = new View(this);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(i == page ? 0xFF70E8FF : 0xFF65758B);
            shape.setCornerRadius(dp(10));
            dot.setBackground(shape);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(i == page ? 24 : 7), dp(7));
            lp.rightMargin = dp(7);
            indicators.addView(dot, lp);
        }
    }

    private void finishOnboarding() {
        if (leaving) return;
        leaving = true;
        handler.removeCallbacks(autoSlide);
        getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE).edit().putBoolean("onboarding_done", true).apply();
        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(autoSlide);
        super.onDestroy();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
}