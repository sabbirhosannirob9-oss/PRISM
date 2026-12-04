package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.*;
import android.view.View;

public class AuthActivity extends Activity {
    private EditText email,password,username; private TextView heading,switchMode,status; private Button submit,showPass; private boolean registering=false,visible=false;
    @Override protected void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xFF070D1B);getWindow().setNavigationBarColor(0xFF070D1B);build();}
    private void build(){
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setGravity(Gravity.CENTER_VERTICAL);page.setPadding(dp(26),dp(30),dp(26),dp(24));page.setBackgroundColor(0xFF070D1B);setContentView(page);
        TextView brand=label("PRISM",16,0xFF70E8FF,true);page.addView(brand);
        heading=label("Welcome back",30,Color.WHITE,true);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(26);page.addView(heading,hp);
        page.addView(label("Connect beyond communication.",15,0xFF9EADC1,false));
        username=field("Username");page.addView(username);username.setVisibility(View.GONE);
        email=field("Email address");page.addView(email);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);password=field("Password");row.addView(password,new LinearLayout.LayoutParams(0,dp(54),1));
        showPass=new Button(this);showPass.setText("Show");showPass.setAllCaps(false);row.addView(showPass);page.addView(row);
        showPass.setOnClickListener(v->{visible=!visible;password.setInputType(visible?InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);password.setSelection(password.length());showPass.setText(visible?"Hide":"Show");});
        status=label("",13,0xFFFFB4A9,false);page.addView(status);
        submit=new Button(this);submit.setText("Sign In");submit.setAllCaps(false);submit.setTextColor(Color.WHITE);submit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF176B89));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(54));bp.topMargin=dp(12);page.addView(submit,bp);
        switchMode=label("New to PRISM? Create account",14,0xFF70E8FF,true);switchMode.setGravity(17);page.addView(switchMode,new LinearLayout.LayoutParams(-1,dp(54)));
        submit.setOnClickListener(v->authenticate());switchMode.setOnClickListener(v->toggle());
    }
    private void toggle(){registering=!registering;username.setVisibility(registering?View.VISIBLE:View.GONE);heading.setText(registering?"Create your account":"Welcome back");submit.setText(registering?"Create Account":"Sign In");switchMode.setText(registering?"Already have an account? Sign in":"New to PRISM? Create account");status.setText("");}
    private void authenticate(){
        String e=email.getText().toString().trim(),p=password.getText().toString(),u=username.getText().toString().trim();
        if(e.isEmpty()||p.length()<6||(registering&&u.length()<3)){status.setText("Enter valid details. Password must contain at least 6 characters.");return;}
        submit.setEnabled(false);
        SupabaseAuth.Callback cb=(ok,msg)->runOnUiThread(()->{submit.setEnabled(true);submit.setText(registering?"Create Account":"Sign In");status.setText(ok?"":msg);if(ok){if(getSharedPreferences(PrismConfig.PREFS,0).getString(PrismConfig.ACCESS_TOKEN,"").isEmpty())Toast.makeText(this,msg,1).show();else{getSharedPreferences(PrismConfig.PREFS,0).edit().putString(PrismConfig.USER_EMAIL,e).apply();startActivity(new Intent(this,MainActivity.class));finish();}}});
        if(registering)SupabaseAuth.signUp(this,e,p,u,cb);else SupabaseAuth.signIn(this,e,p,cb);
    }
    private EditText field(String h){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(h);e.setTextColor(Color.WHITE);e.setHintTextColor(0xFF8294AA);e.setPadding(dp(14),0,dp(14),0);e.setBackgroundColor(0xFF101D32);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.topMargin=dp(14);e.setLayoutParams(p);if(h.equals("Password"))e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);if(h.equals("Email address"))e.setInputType(33);return e;}
    private TextView label(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,1);return t;}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
}
