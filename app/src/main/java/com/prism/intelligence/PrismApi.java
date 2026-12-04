package com.prism.intelligence;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public final class PrismApi {
    public interface Result { void done(boolean ok, String body); }
    private static final ExecutorService IO = Executors.newFixedThreadPool(2);
    private PrismApi() {}

    public static void get(Context c, String path, Result cb) { request(c,"GET",path,null,cb); }
    public static void post(Context c, String path, JSONObject data, Result cb) { request(c,"POST",path,data,cb); }
    public static void patch(Context c, String path, JSONObject data, Result cb) { request(c,"PATCH",path,data,cb); }
    public static void delete(Context c, String path, Result cb) { request(c,"DELETE",path,null,cb); }

    private static void request(Context c,String method,String path,JSONObject data,Result cb) {
        IO.execute(() -> {
            HttpURLConnection h=null;
            try {
                SharedPreferences p=c.getSharedPreferences(PrismConfig.PREFS,Context.MODE_PRIVATE);
                String token=p.getString(PrismConfig.ACCESS_TOKEN,"");
                URL u=new URL(PrismConfig.SUPABASE_URL+"/rest/v1/"+path);
                h=(HttpURLConnection)u.openConnection();
                h.setRequestMethod(method); h.setConnectTimeout(12000); h.setReadTimeout(15000);
                h.setRequestProperty("apikey",PrismConfig.SUPABASE_PUBLISHABLE_KEY);
                h.setRequestProperty("Authorization","Bearer "+(token.isEmpty()?PrismConfig.SUPABASE_PUBLISHABLE_KEY:token));
                h.setRequestProperty("Content-Type","application/json");
                h.setRequestProperty("Accept","application/json");
                h.setRequestProperty("Prefer","return=representation");
                if(data!=null){h.setDoOutput(true); try(OutputStream o=h.getOutputStream()){o.write(data.toString().getBytes(StandardCharsets.UTF_8));}}
                int code=h.getResponseCode(); InputStream s=code>=200&&code<300?h.getInputStream():h.getErrorStream();
                ByteArrayOutputStream b=new ByteArrayOutputStream(); if(s!=null){byte[] buf=new byte[4096];int n;while((n=s.read(buf))!=-1)b.write(buf,0,n);}
                String body=b.toString("UTF-8"); cb.done(code>=200&&code<300,body);
            } catch(Exception e){cb.done(false,"Network error: "+e.getMessage());}
            finally{if(h!=null)h.disconnect();}
        });
    }
    public static JSONObject obj(String... kv) {
        JSONObject j=new JSONObject();
        try { for(int i=0;i+1<kv.length;i+=2) j.put(kv[i],kv[i+1]); } catch(Exception ignored){}
        return j;
    }
}
