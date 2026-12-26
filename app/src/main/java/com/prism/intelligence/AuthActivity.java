
package com.prism.intelligence;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class AuthActivity extends Activity {

    private EditText email, password, username;
    private TextView heading, switchMode, status;
    private Button submit, showPass, demoButton;

    private boolean registering = false;
    private boolean visible = false;
    private boolean busy = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(0xFF070D1B);
        getWindow().setNavigationBarColor(0xFF070D1B);

        build();
    }

    private void build() {

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_VERTICAL);
        page.setPadding(dp(26), dp(30), dp(26), dp(24));
        page.setBackgroundColor(0xFF070D1B);

        setContentView(page);

        TextView brand = label("PRISM", 18, 0xFF70E8FF, true);
        page.addView(brand);

        heading = label("Welcome back", 30, Color.WHITE, true);

        LinearLayout.LayoutParams hp =
                new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(26);

        page.addView(heading, hp);

        page.addView(label(
                "Connect beyond communication.",
                15,
                0xFF9EADC1,
                false
        ));

        username = field("Username");
        page.addView(username);
        username.setVisibility(View.GONE);

        email = field("Email address");
        email.setInputType(
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );
        page.addView(email);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);

        password = field("Password");
        password.setInputType(
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        row.addView(password,
                new LinearLayout.LayoutParams(0, dp(54), 1));

        showPass = new Button(this);
        showPass.setText("Show");
        showPass.setAllCaps(false);

        row.addView(showPass);
        page.addView(row);

        showPass.setOnClickListener(v -> {
            visible = !visible;

            password.setInputType(
                    visible
                            ? InputType.TYPE_CLASS_TEXT |
                              InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                            : InputType.TYPE_CLASS_TEXT |
                              InputType.TYPE_TEXT_VARIATION_PASSWORD
            );

            password.setSelection(password.length());
            showPass.setText(visible ? "Hide" : "Show");
        });

        status = label("", 13, 0xFFFFB4A9, false);
        page.addView(status);

        submit = new Button(this);
        submit.setText("Sign In");
        submit.setAllCaps(false);
        submit.setTextColor(Color.WHITE);
        submit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF176B89)
        );

        LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(-1, dp(54));
        bp.topMargin = dp(12);

        page.addView(submit, bp);

        demoButton = new Button(this);
        demoButton.setText("Explore with Demo Account");
        demoButton.setAllCaps(false);
        demoButton.setTextColor(0xFF70E8FF);
        demoButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF14243A)
        );
        LinearLayout.LayoutParams dpButton =
                new LinearLayout.LayoutParams(-1, dp(52));
        dpButton.topMargin = dp(10);
        page.addView(demoButton, dpButton);
        demoButton.setOnClickListener(v -> enterDemo());

        switchMode = label(
                "New to PRISM? Create account",
                14,
                0xFF70E8FF,
                true
        );

        switchMode.setGravity(Gravity.CENTER);
        page.addView(switchMode,
                new LinearLayout.LayoutParams(-1, dp(54)));

        submit.setOnClickListener(v -> authenticate());
        switchMode.setOnClickListener(v -> toggle());
    }

    private void enterDemo() {
        if (busy) return;
        getSharedPreferences(PrismConfig.PREFS, MODE_PRIVATE).edit()
                .putBoolean("demo_mode", true)
                .putBoolean("onboarding_done", true)
                .putString(PrismConfig.USER_EMAIL, "demo@prism.local")
                .putString("demo_display_name", "Demo Member")
                .apply();
        PrismSecureStore.clear(this);
        Intent intent = new Intent(this, NativeMainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void toggle() {

        if (busy) return;

        registering = !registering;

        username.setVisibility(
                registering ? View.VISIBLE : View.GONE
        );

        heading.setText(
                registering ? "Create your account" : "Welcome back"
        );

        submit.setText(
                registering ? "Create Account" : "Sign In"
        );

        switchMode.setText(
                registering
                        ? "Already have an account? Sign in"
                        : "New to PRISM? Create account"
        );

        status.setText("");
    }

    private void authenticate() {

        if (busy) return;

        String e = email.getText().toString().trim();
        String p = password.getText().toString();
        String u = username.getText().toString().trim();

        if (e.isEmpty() || !e.contains("@")) {
            status.setText("Enter a valid email address.");
            return;
        }

        if (p.length() < 6) {
            status.setText("Password must contain at least 6 characters.");
            return;
        }

        if (registering && u.length() < 3) {
            status.setText("Username must contain at least 3 characters.");
            return;
        }

        busy = true;
        submit.setEnabled(false);
        status.setText("Please wait...");

        SupabaseAuth.Callback callback = (success, message) -> {

            busy = false;
            submit.setEnabled(true);

            if (!success) {
                status.setText(message);
                return;
            }

            String token = PrismSecureStore.get(this, PrismConfig.ACCESS_TOKEN);

            if (token == null || token.isEmpty()) {
                status.setText(message);
                return;
            }

            getSharedPreferences(
                    PrismConfig.PREFS,
                    MODE_PRIVATE
            ).edit()
                    .putString(PrismConfig.USER_EMAIL, e)
                    .apply();

            PrismPush.register(this);

            Intent intent = new Intent(this, NativeMainActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        };

        if (registering) {
            SupabaseAuth.signUp(this, e, p, u, callback);
        } else {
            SupabaseAuth.signIn(this, e, p, callback);
        }
    }

    private EditText field(String hint) {

        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xFF8294AA);
        e.setPadding(dp(14), 0, dp(14), 0);
        e.setBackgroundColor(0xFF101D32);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, dp(54));
        lp.topMargin = dp(14);

        e.setLayoutParams(lp);

        return e;
    }

    private TextView label(String value, int size, int color, boolean bold) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) t.setTypeface(null, 1);

        return t;
    }

    private int dp(float n) {
        return (int) (
                n * getResources().getDisplayMetrics().density + .5f
        );
    }
}
