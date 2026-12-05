
package com.prism.intelligence;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SupabaseAuth {

    public interface Callback {
        void onResult(boolean success, String message);
    }

    private static final ExecutorService IO =
            Executors.newSingleThreadExecutor();

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    private SupabaseAuth() {}

    public static void signIn(
            Context context,
            String email,
            String password,
            Callback callback
    ) {
        try {
            JSONObject body = new JSONObject();
            body.put("email", email.trim());
            body.put("password", password);

            request(context,
                    "/auth/v1/token?grant_type=password",
                    body,
                    callback);

        } catch (Exception e) {
            deliver(callback, false, "Unable to prepare sign in request.");
        }
    }

    public static void signUp(
            Context context,
            String email,
            String password,
            String username,
            Callback callback
    ) {
        try {
            JSONObject metadata = new JSONObject();
            metadata.put("username", username.trim());
            metadata.put("display_name", username.trim());

            JSONObject body = new JSONObject();
            body.put("email", email.trim());
            body.put("password", password);
            body.put("data", metadata);

            request(context,
                    "/auth/v1/signup",
                    body,
                    callback);

        } catch (Exception e) {
            deliver(callback, false, "Unable to prepare sign up request.");
        }
    }

    private static void request(
            Context context,
            String path,
            JSONObject body,
            Callback callback
    ) {

        Context app = context.getApplicationContext();

        IO.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(
                        PrismConfig.SUPABASE_URL + path
                );

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                connection.setRequestProperty(
                        "apikey",
                        PrismConfig.SUPABASE_PUBLISHABLE_KEY
                );

                connection.setRequestProperty(
                        "Authorization",
                        "Bearer " + PrismConfig.SUPABASE_PUBLISHABLE_KEY
                );

                byte[] bytes = body.toString().getBytes(
                        StandardCharsets.UTF_8
                );

                try (OutputStream out = connection.getOutputStream()) {
                    out.write(bytes);
                }

                int code = connection.getResponseCode();

                InputStream stream =
                        code >= 200 && code < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                StringBuilder response = new StringBuilder();

                if (stream != null) {
                    try (
                            BufferedReader reader =
                                    new BufferedReader(
                                            new InputStreamReader(
                                                    stream,
                                                    StandardCharsets.UTF_8
                                            )
                                    )
                    ) {
                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                JSONObject data = new JSONObject(
                        response.toString()
                );

                if (code >= 200 && code < 300) {

                    String token = data.optString(
                            "access_token",
                            ""
                    );

                    String refresh = data.optString(
                            "refresh_token",
                            ""
                    );

                    JSONObject user = data.optJSONObject("user");

                    String userId = user == null
                            ? ""
                            : user.optString("id", "");

                    if (!token.isEmpty()) {

                        SharedPreferences prefs =
                                app.getSharedPreferences(
                                        PrismConfig.PREFS,
                                        Context.MODE_PRIVATE
                                );

                        prefs.edit()
                                .putString(PrismConfig.ACCESS_TOKEN, token)
                                .putString(PrismConfig.REFRESH_TOKEN, refresh)
                                .putString(PrismConfig.USER_ID, userId)
                                .putString(
                                        PrismConfig.USER_EMAIL,
                                        body.optString("email", "")
                                )
                                .apply();

                        deliver(
                                callback,
                                true,
                                "Welcome to PRISM."
                        );

                    } else {

                        deliver(
                                callback,
                                true,
                                "Check your email to confirm your account, then sign in."
                        );
                    }

                } else {

                    String error = data.optString(
                            "msg",
                            data.optString(
                                    "message",
                                    data.optString(
                                            "error_description",
                                            "Authentication failed."
                                    )
                            )
                    );

                    deliver(callback, false, error);
                }

            } catch (Exception e) {

                deliver(
                        callback,
                        false,
                        "Connection failed. Check your internet and try again."
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private static void deliver(
            Callback callback,
            boolean success,
            String message
    ) {

        if (callback != null) {
            MAIN.post(() ->
                    callback.onResult(success, message)
            );
        }
    }
}
