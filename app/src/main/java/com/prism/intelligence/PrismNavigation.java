package com.prism.intelligence;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** A dedicated, reusable five-destination navigation bar. No emoji or icon-font dependency. */
public final class PrismNavigation extends LinearLayout {
    public interface Listener { void onDestinationSelected(int index); }
    private final String[] labels = {"Home", "Connect", "Core", "Messages", "Profile"};
    private final TextView[] items = new TextView[5];
    private int selected = 0;
    private Listener listener;

    public PrismNavigation(Context context) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);
        setPadding(dp(8), dp(7), dp(8), dp(7));
        setBackgroundColor(Color.rgb(10, 20, 37));
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView item = new TextView(context);
            item.setText(labels[i]);
            item.setTextSize(11);
            item.setGravity(Gravity.CENTER);
            item.setSingleLine(true);
            item.setTypeface(null, Typeface.BOLD);
            LayoutParams lp = new LayoutParams(0, -1, 1f);
            lp.setMargins(dp(2), 0, dp(2), 0);
            addView(item, lp);
            items[i] = item;
            item.setOnClickListener(v -> {
                if (listener != null) listener.onDestinationSelected(index);
            });
        }
        setSelectedDestination(0);
    }

    public void setListener(Listener value) { listener = value; }

    public void setSelectedDestination(int index) {
        selected = Math.max(0, Math.min(4, index));
        for (int i = 0; i < items.length; i++) {
            boolean active = i == selected;
            items[i].setTextColor(active ? Color.rgb(112, 232, 255) : Color.rgb(147, 164, 187));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(active ? Color.rgb(20, 49, 69) : Color.TRANSPARENT);
            bg.setCornerRadius(dp(13));
            items[i].setBackground(bg);
        }
    }

    public int getSelectedDestination() { return selected; }
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + .5f); }
}