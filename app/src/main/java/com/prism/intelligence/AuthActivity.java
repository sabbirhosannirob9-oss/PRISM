package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class AuthActivity extends Activity {
    private EditText email, password, username;
    private TextView heading, switchMode, status;
    private Button submit;
    private boolean registering = false;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF070D1B);
        getWindow().setNavigationBarColor(0xFF070D1B);
        build();
    }

    private void build() {
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(26), dp(36), dp(26), dp(24)); page.setGravity(Gravity.CENTER_VERTICAL);
        page.setBackgroundColor(0xFF070D1B); setContentView(page);
        TextView brand = label("PRISM", 15, 0xFF70E8FF, true); page.addView(brand);
        heading = label("Welcome back", 30, Color.WHITE, true); LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(28); page.addView(heading,hp);
        TextView intro = label("Connect beyond communication.", 15, 0xFF9EADC1, false); page.addView(intro);
        username = field("Username"); page.addView(username); username.setVisibility(android.view.View.GONE);
        email = field("Email address"); page.addView(email);
        password = field("Password"); page.addView(password);
        status = label("", 13, 0xFFFFB4A9, false); page.addView(status);
        submit = new Button(this); submit.setText("Sign In"); submit.setAllCaps(false); submit.setTextColor(Color.WHITE);
        submit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF176B89));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1,dp(54)); bp.topMargin=dp(12); page.addView(submit,bp);
        switchMode = label("New to PRISM? Create account", 14, 0xFF70E8FF, true);
        switchMode.setGravity(Gravity.CENTER); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,dp(54)); page.addView(switchMode,sp);
        submit.setOnClickListener(v -> authenticate());
        switchMode.setOnClickListener(v -> toggleMode());
    }

    private void toggleMode() {
        registering = !registering;
        username.setVisibility(registering ? android.view.View.VISIBLE : android.view.View.GONE);
        heading.setText(registering ? "Create your account" : "Welcome back");
        submit.setText(registering ? "Create Account" : "Sign In");
        switchMode.setText(registering ? "Already have an account? Sign in" : "New to PRISM? Create account");
        status.setText("");
    }

    private void authenticate() {
        String e = email.getText().toString().trim();
        String p = password.getText().toString();
        String u = username.getText().toString().trim();
        if (e.isEmpty() || p.length() < 6 || (registering && u.length() < 3)) {
            status.setText(registering ? "Enter a valid email, username (3+ characters) and password (6+ characters)." : "Enter your email and a password of at least 6 characters.");
            return;
        }
        submit.setEnabled(false); submit.setText("Please wait...");
        SupabaseAuth.Callback cb = (ok, message) -> runOnUiThread(() -> {
            submit.setEnabled(true); submit.setText(registering ? "Create Account" : "Sign In");
            status.setText(ok ? "" : message);
            if (ok) {
                if (getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE).getString(PrismConfig.ACCESS_TOKEN, "").isEmpty()) {
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                } else {
                    startActivity(new Intent(this, MainActivity.class)); finish();
                }
            }
        });
        if (registering) SupabaseAuth.signUp(this, e, p, u, cb);
        else SupabaseAuth.signIn(this, e, p, cb);
    }

    private EditText field(String hint) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xFF8294AA); e.setHint(hint); e.setPadding(dp(14),0,dp(14),0);
        e.setBackgroundResource(R.drawable.panel);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,dp(54)); p.topMargin=dp(14); e.setLayoutParams(p);
        if (hint.equals("Password")) e.setInputType(129);
        if (hint.equals("Email address")) e.setInputType(33);
        return e;
    }
    private TextView label(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,1); return t;
    }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
}
