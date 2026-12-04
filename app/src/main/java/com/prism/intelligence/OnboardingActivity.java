package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public class OnboardingActivity extends Activity {
    private int page=0;
    private final String[] titles={"Beyond Communication","Your World, Connected","Intelligence Meets Connection"};
    private final String[] subs={"Meet people and build meaningful connections.","Share ideas, moments and experiences in one connected space.","Discover a smarter digital experience, designed around you."};
    private final int[] images={R.drawable.image1,R.drawable.image2,R.drawable.image3};
    private ImageView photo; private TextView title,sub,step; private LinearLayout dots;
    @Override protected void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.TRANSPARENT);getWindow().setNavigationBarColor(Color.BLACK);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);build();render();}
    private void build(){
        FrameLayout frame=new FrameLayout(this);setContentView(frame);
        photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);frame.addView(photo,new FrameLayout.LayoutParams(-1,-1));
        View shade=new View(this);shade.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x22000000,0x33000000,0xF5070D1B}));frame.addView(shade,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(26),dp(58),dp(26),dp(28));FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);frame.addView(panel,pp);
        panel.addView(label("PRISM  /  CONNECT BEYOND COMMUNICATION",12,0xFF70E8FF,true));
        step=label("01 / 03",12,0xFFB7C7D9,true);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(28);panel.addView(step,sp);
        title=label("",32,Color.WHITE,true);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(10);panel.addView(title,tp);
        sub=label("",15,0xFFE1E8F0,false);LinearLayout.LayoutParams xp=new LinearLayout.LayoutParams(-1,-2);xp.topMargin=dp(8);panel.addView(sub,xp);
        dots=new LinearLayout(this);dots.setPadding(0,dp(22),0,dp(16));panel.addView(dots);
        Button next=new Button(this);next.setText("Next");next.setAllCaps(false);next.setTextColor(Color.WHITE);next.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF12627F));panel.addView(next,new LinearLayout.LayoutParams(-1,dp(52)));
        next.setOnClickListener(v->{if(page<2){page++;render();}else finishOnboarding();});
        TextView skip=label("Skip",13,0xFFCFD9E6,true);skip.setGravity(17);panel.addView(skip,new LinearLayout.LayoutParams(-1,dp(40)));skip.setOnClickListener(v->finishOnboarding());
    }
    private void render(){photo.setImageResource(images[page]);photo.setAlpha(0.2f);photo.animate().alpha(1f).setDuration(320).start();title.setText(titles[page]);sub.setText(subs[page]);step.setText(String.format("%02d / 03",page+1));dots.removeAllViews();for(int i=0;i<3;i++){View d=new View(this);d.setBackgroundColor(i==page?0xFF70E8FF:0xFF65758B);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(i==page?24:7),dp(7));p.rightMargin=dp(7);dots.addView(d,p);} }
    private void finishOnboarding(){getSharedPreferences(PrismConfig.PREFS,0).edit().putBoolean("onboarding_done",true).apply();startActivity(new Intent(this,AuthActivity.class));finish();}
    private TextView label(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,1);return t;}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
}
