package com.prism.intelligence;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private LinearLayout content, nav;
    private final String[] tabs = {"Home","Connect","Core","Messages","Profile"};
    private final String[] descriptions = {
        "Your personal space for a connected life.",
        "Discover people and build meaningful connections.",
        "Your central command for ideas, focus and intelligence.",
        "Your private conversations and shared spaces.",
        "Your digital identity and privacy controls."
    };
    private int active = 0;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE).getString(PrismConfig.ACCESS_TOKEN, "").isEmpty()) {
            finish(); return;
        }
        getWindow().setStatusBarColor(0xFF070D1B); getWindow().setNavigationBarColor(0xFF070D1B);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(0xFF070D1B); setContentView(root);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(24),dp(30),dp(24),dp(20));
        root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        nav = new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(dp(6),dp(9),dp(6),dp(9)); nav.setBackgroundColor(0xFF0B1425);
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(66)));
        render();
    }
    private void render() {
        content.removeAllViews();
        TextView brand = label("PRISM  /  CONNECTED INTELLIGENCE",12,0xFF70E8FF,true); content.addView(brand);
        TextView title = label(tabs[active],32,Color.WHITE,true); LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(26);content.addView(title,tp);
        TextView desc = label(descriptions[active],15,0xFF9EADC1,false); LinearLayout.LayoutParams dp0=new LinearLayout.LayoutParams(-1,-2);dp0.topMargin=dp(8);content.addView(desc,dp0);
        if(active==0){
            TextView greeting=label("A clearer way to connect.",22,Color.WHITE,true); LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(36);content.addView(greeting,gp);
            TextView card=label("Your PRISM space is ready. Discover people, exchange ideas and bring your digital world together.",16,0xFFD5E2F0,false);
            card.setPadding(dp(18),dp(22),dp(18),dp(22));card.setBackgroundResource(R.drawable.panel);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(18);content.addView(card,cp);
        }
        nav.removeAllViews();
        for(int i=0;i<tabs.length;i++){
            final int index=i; TextView item=label(tabs[i],11,i==active?0xFF70E8FF:0xFF8797AD,i==active);
            item.setGravity(Gravity.CENTER); item.setPadding(dp(2),dp(8),dp(2),dp(8));
            nav.addView(item,new LinearLayout.LayoutParams(0,-1,1));
            item.setOnClickListener(v->{active=index;render();});
        }
    }
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
}
