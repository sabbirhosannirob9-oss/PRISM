package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Native, user-controlled three-step PRISM onboarding. */
public class OnboardingActivity extends Activity {
    private static final String PREF_ONBOARDING_DONE = "onboarding_done";
    private final int[] images = {
        R.drawable.image1, R.drawable.image2, R.drawable.image3
    };
    private final String[] titles = {
        "Beyond Communication",
        "Your World, Connected",
        "Intelligence Meets Connection"
    };
    private final String[] descriptions = {
        "A more thoughtful way to meet people, share ideas and build meaningful connections.",
        "Discover people, conversations and communities that match the way you think.",
        "Bring your conversations, shared spaces and everyday connections into one intelligent experience."
    };

    private int page = 0;
    private ImageView background;
    private TextView counter, title, description, skip;
    private LinearLayout indicators;
    private Button next;
    private boolean leaving = false;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) page = Math.max(0, Math.min(2, state.getInt("page", 0)));
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(0xFF070D1B);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        build();
        render(false);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("page", page);
        super.onSaveInstanceState(out);
    }

    private void build() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF070D1B);
        setContentView(root);

        background = new ImageView(this);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(background, new FrameLayout.LayoutParams(-1, -1));

        View overlay = new View(this);
        GradientDrawable shade = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x26040A16, 0x4D06101F, 0xF2070D1B}
        );
        overlay.setBackground(shade);
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(24), dp(48), dp(24), 0);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-1, dp(96), Gravity.TOP);
        root.addView(top, tp);

        TextView brand = text("PRISM", 18, 0xFF70E8FF, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        skip = text("Skip", 14, Color.WHITE, true);
        skip.setPadding(dp(14), dp(10), dp(4), dp(10));
        top.addView(skip);
        skip.setOnClickListener(v -> finishOnboarding());

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(26), 0, dp(26), dp(30));
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        root.addView(content, cp);

        counter = text("01 / 03", 11, 0xFFB8C8D9, true);
        content.addView(counter);

        title = text("", 34, Color.WHITE, true);
        title.setLineSpacing(dp(1), 1.0f);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(12);
        content.addView(title, hp);

        description = text("", 15, 0xFFE1EAF4, false);
        description.setLineSpacing(dp(5), 1.0f);
        LinearLayout.LayoutParams dpv = new LinearLayout.LayoutParams(-1, -2);
        dpv.topMargin = dp(12);
        content.addView(description, dpv);

        indicators = new LinearLayout(this);
        indicators.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, dp(34));
        ip.topMargin = dp(14);
        content.addView(indicators, ip);

        next = new Button(this);
        next.setAllCaps(false);
        next.setTextColor(Color.WHITE);
        next.setTextSize(15);
        next.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        next.setBackground(buttonBackground());
        next.setElevation(dp(3));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(56));
        bp.topMargin = dp(12);
        content.addView(next, bp);
        next.setOnClickListener(v -> {
            if (page < images.length - 1) {
                page++;
                render(true);
            } else {
                finishOnboarding();
            }
        });
    }

    private void render(boolean animate) {
        background.setImageResource(images[page]);
        if (animate) {
            background.setAlpha(0.45f);
            background.animate().alpha(1f).setDuration(420).start();
        }
        counter.setText(String.format(java.util.Locale.US, "%02d / 03", page + 1));
        title.setText(titles[page]);
        description.setText(descriptions[page]);
        next.setText(page == images.length - 1 ? "Get Started" : "Continue");
        skip.setVisibility(page == images.length - 1 ? View.INVISIBLE : View.VISIBLE);

        indicators.removeAllViews();
        for (int i = 0; i < images.length; i++) {
            View dot = new View(this);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(i == page ? 0xFF70E8FF : 0xFF65758B);
            shape.setCornerRadius(dp(8));
            dot.setBackground(shape);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(i == page ? 25 : 7), dp(7)
            );
            lp.rightMargin = dp(7);
            indicators.addView(dot, lp);
        }
    }

    private void finishOnboarding() {
        if (leaving) return;
        leaving = true;
        getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE)
            .edit().putBoolean(PREF_ONBOARDING_DONE, true).apply();
        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private GradientDrawable buttonBackground() {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xFF087FA0, 0xFF16A7C5}
        );
        d.setCornerRadius(dp(16));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
