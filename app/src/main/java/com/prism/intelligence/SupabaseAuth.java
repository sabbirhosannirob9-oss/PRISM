package com.prism.intelligence;

import android.content.Context;
import android.content.SharedPreferences;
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
    public interface Callback { void onResult(boolean success, String message); }
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private SupabaseAuth() {}

    public static void signIn(Context context, String email, String password, Callback callback) {
        request(context, "/auth/v1/token?grant_type=password",
                new JSONObjectSafe().put("email", email).put("password", password), callback);
    }

    public static void signUp(Context context, String email, String password, String username, Callback callback) {
        JSONObjectSafe body = new JSONObjectSafe().put("email", email).put("password", password)
                .put("data", new JSONObjectSafe().put("username", username).put("display_name", username).json());
        request(context, "/auth/v1/signup", body, callback);
    }

    private static void request(Context context, String path, JSONObjectSafe body, Callback callback) {
        IO.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(PrismConfig.SUPABASE_URL + path);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("apikey", PrismConfig.SUPABASE_PUBLISHABLE_KEY);
                connection.setRequestProperty("Authorization", "Bearer " + PrismConfig.SUPABASE_PUBLISHABLE_KEY);
                byte[] bytes = body.json().toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream out = connection.getOutputStream()) { out.write(bytes); }
                int code = connection.getResponseCode();
                InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
                StringBuilder response = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line; while ((line = reader.readLine()) != null) response.append(line);
                }
                JSONObject data = new JSONObject(response.toString());
                if (code >= 200 && code < 300) {
                    String token = data.optString("access_token", "");
                    String refresh = data.optString("refresh_token", "");
                    String userId = data.optJSONObject("user") == null ? "" : data.optJSONObject("user").optString("id", "");
                    if (!token.isEmpty()) {
                        SharedPreferences prefs = context.getSharedPreferences(PrismConfig.PREFS, Context.MODE_PRIVATE);
                        prefs.edit().putString(PrismConfig.ACCESS_TOKEN, token)
                                .putString(PrismConfig.REFRESH_TOKEN, refresh)
                                .putString(PrismConfig.USER_ID, userId).apply();
                        callback.onResult(true, "Welcome to PRISM.");
                    } else {
                        callback.onResult(true, "Check your email to confirm your account, then sign in.");
                    }
                } else {
                    callback.onResult(false, data.optString("msg", data.optString("message", data.optString("error_description", "Authentication failed."))));
                }
            } catch (Exception e) {
                callback.onResult(false, "Connection failed. Check your internet and try again.");
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private static final class JSONObjectSafe {
        private final JSONObject value = new JSONObject();
        JSONObjectSafe put(String key, String v) {
            try { value.put(key, v); } catch (Exception ignored) {}
            return this;
        }
        JSONObjectSafe put(String key, JSONObject v) {
            try { value.put(key, v); } catch (Exception ignored) {}
            return this;
        }
        JSONObject json() { return value; }
    }
}
