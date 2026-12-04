package com.prism.intelligence;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PrismApi {
    public interface Result { void done(boolean ok, String body); }
    private static final ExecutorService IO = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private PrismApi() {}

    public static void get(Context c, String path, Result cb) { request(c, "GET", path, null, cb, null); }
    public static void post(Context c, String path, JSONObject data, Result cb) { request(c, "POST", path, data, cb, "return=representation"); }
    public static void patch(Context c, String path, JSONObject data, Result cb) { request(c, "PATCH", path, data, cb, "return=representation"); }
    public static void delete(Context c, String path, Result cb) { request(c, "DELETE", path, null, cb, "return=minimal"); }

    private static void request(Context c, String method, String path, JSONObject data, Result cb, String prefer) {
        IO.execute(() -> {
            HttpURLConnection h = null;
            boolean ok = false;
            String response = "";
            try {
                SharedPreferences p = c.getSharedPreferences(PrismConfig.PREFS, Context.MODE_PRIVATE);
                String token = p.getString(PrismConfig.ACCESS_TOKEN, "");
                URL u = new URL(PrismConfig.SUPABASE_URL + "/rest/v1/" + path);
                h = (HttpURLConnection) u.openConnection();
                h.setRequestMethod(method);
                h.setConnectTimeout(15000);
                h.setReadTimeout(20000);
                h.setRequestProperty("apikey", PrismConfig.SUPABASE_PUBLISHABLE_KEY);
                h.setRequestProperty("Authorization", "Bearer " + (token.isEmpty() ? PrismConfig.SUPABASE_PUBLISHABLE_KEY : token));
                h.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                h.setRequestProperty("Accept", "application/json");
                if (prefer != null) h.setRequestProperty("Prefer", prefer);
                if (data != null) {
                    h.setDoOutput(true);
                    byte[] bytes = data.toString().getBytes(StandardCharsets.UTF_8);
                    try (OutputStream out = h.getOutputStream()) { out.write(bytes); }
                }
                int code = h.getResponseCode();
                InputStream stream = code >= 200 && code < 300 ? h.getInputStream() : h.getErrorStream();
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                if (stream != null) {
                    byte[] buffer = new byte[4096];
                    int n;
                    while ((n = stream.read(buffer)) != -1) out.write(buffer, 0, n);
                    stream.close();
                }
                response = out.toString("UTF-8");
                ok = code >= 200 && code < 300;
            } catch (Exception e) {
                response = "Network error: " + e.getMessage();
            } finally {
                if (h != null) h.disconnect();
            }
            final boolean resultOk = ok;
            final String resultBody = response;
            if (cb != null) MAIN.post(() -> cb.done(resultOk, resultBody));
        });
    }

    public static JSONObject obj(String... pairs) {
        JSONObject j = new JSONObject();
        try { for (int i = 0; i + 1 < pairs.length; i += 2) j.put(pairs[i], pairs[i + 1]); }
        catch (Exception ignored) {}
        return j;
    }

    public static String q(String value) {
        try { return java.net.URLEncoder.encode(value, "UTF-8"); }
        catch (Exception e) { return value; }
    }
}