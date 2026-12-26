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

/** REST client with serialized refresh-token rotation and one automatic 401 retry. */
public final class PrismApi {
    public interface Result { void done(boolean ok, String body); }
    private static final ExecutorService IO = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object SESSION_LOCK = new Object();
    private PrismApi() {}

    public static void get(Context c,String path,Result cb){request(c,"GET",path,null,cb,null);}
    public static void post(Context c,String path,JSONObject data,Result cb){request(c,"POST",path,data,cb,"return=representation");}
    public static void patch(Context c,String path,JSONObject data,Result cb){request(c,"PATCH",path,data,cb,"return=representation");}
    public static void delete(Context c,String path,Result cb){request(c,"DELETE",path,null,cb,"return=minimal");}

    private static void request(Context context,String method,String path,JSONObject data,Result cb,String prefer){
        final Context app=context.getApplicationContext();
        IO.execute(()->{
            HttpResult result=perform(app,method,path,data,prefer,true);
            boolean ok=result.code>=200&&result.code<300;
            String body=ok?result.body:toFriendlyMessage(result.code,result.body);
            if(cb!=null) MAIN.post(()->cb.done(ok,body));
        });
    }

    private static HttpResult perform(Context c,String method,String path,JSONObject data,String prefer,boolean retry){
        SharedPreferences prefs=c.getSharedPreferences(PrismConfig.PREFS,Context.MODE_PRIVATE);
        String token=PrismSecureStore.get(c,PrismConfig.ACCESS_TOKEN);
        if(token.isEmpty()) token=PrismConfig.SUPABASE_PUBLISHABLE_KEY;
        HttpResult first=send(method,path,data,prefer,token);
        if(first.code==401 && retry){
            String refreshed;
            synchronized(SESSION_LOCK){
                String current=prefs.getString(PrismConfig.ACCESS_TOKEN,"");
                // Another request may already have rotated the token while this request was in flight.
                if(!current.isEmpty()&&!current.equals(token)) refreshed=current;
                else refreshed=refresh(c,prefs);
            }
            if(refreshed!=null&&!refreshed.isEmpty()) return send(method,path,data,prefer,refreshed);
            PrismSecureStore.remove(c,PrismConfig.ACCESS_TOKEN);\n            PrismSecureStore.remove(c,PrismConfig.REFRESH_TOKEN);\n            prefs.edit().remove(PrismConfig.USER_ID).apply();
            return new HttpResult(401,"SESSION_EXPIRED");
        }
        return first;
    }

    private static String refresh(Context c,SharedPreferences prefs){
        String refresh=PrismSecureStore.get(c,PrismConfig.REFRESH_TOKEN);
        if(refresh.isEmpty()) return null;
        JSONObject body=new JSONObject();
        try{body.put("refresh_token",refresh);}catch(Exception ignored){}
        HttpResult r=sendAuth("/auth/v1/token?grant_type=refresh_token",body);
        if(r.code<200||r.code>=300) return null;
        try{
            JSONObject j=new JSONObject(r.body);
            String access=j.optString("access_token","");
            String nextRefresh=j.optString("refresh_token",refresh);
            JSONObject user=j.optJSONObject("user");
            if(access.isEmpty()) return null;
            PrismSecureStore.put(c,PrismConfig.ACCESS_TOKEN,access);\n            PrismSecureStore.put(c,PrismConfig.REFRESH_TOKEN,nextRefresh);\n            SharedPreferences.Editor e=prefs.edit();
            if(user!=null&&!user.optString("id","").isEmpty()) e.putString(PrismConfig.USER_ID,user.optString("id"));
            e.apply();
            return access;
        }catch(Exception e){return null;}
    }

    private static HttpResult send(String method,String path,JSONObject data,String prefer,String token){
        HttpURLConnection h=null;
        try{
            String clean=path.startsWith("/")?path.substring(1):path;
            URL u=new URL(PrismConfig.SUPABASE_URL+"/rest/v1/"+clean);
            h=(HttpURLConnection)u.openConnection();h.setRequestMethod(method);h.setConnectTimeout(12000);h.setReadTimeout(18000);
            h.setRequestProperty("apikey",PrismConfig.SUPABASE_PUBLISHABLE_KEY);
            h.setRequestProperty("Authorization","Bearer "+token);
            h.setRequestProperty("Content-Type","application/json; charset=utf-8");h.setRequestProperty("Accept","application/json");
            if(prefer!=null)h.setRequestProperty("Prefer",prefer);
            if(data!=null){h.setDoOutput(true);try(OutputStream out=h.getOutputStream()){out.write(data.toString().getBytes(StandardCharsets.UTF_8));}}
            int code=h.getResponseCode();InputStream in=code>=200&&code<300?h.getInputStream():h.getErrorStream();
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            if(in!=null){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);in.close();}
            return new HttpResult(code,out.toString("UTF-8"));
        }catch(Exception e){return new HttpResult(-1,"NETWORK_ERROR");}
        finally{if(h!=null)h.disconnect();}
    }

    private static HttpResult sendAuth(String path,JSONObject data){
        HttpURLConnection h=null;
        try{
            URL u=new URL(PrismConfig.SUPABASE_URL+path);h=(HttpURLConnection)u.openConnection();h.setRequestMethod("POST");h.setConnectTimeout(12000);h.setReadTimeout(15000);h.setDoOutput(true);
            h.setRequestProperty("apikey",PrismConfig.SUPABASE_PUBLISHABLE_KEY);h.setRequestProperty("Authorization","Bearer "+PrismConfig.SUPABASE_PUBLISHABLE_KEY);h.setRequestProperty("Content-Type","application/json");
            try(OutputStream out=h.getOutputStream()){out.write(data.toString().getBytes(StandardCharsets.UTF_8));}
            int code=h.getResponseCode();InputStream in=code>=200&&code<300?h.getInputStream():h.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();
            if(in!=null){byte[] b=new byte[2048];int n;while((n=in.read(b))!=-1)out.write(b,0,n);in.close();}return new HttpResult(code,out.toString("UTF-8"));
        }catch(Exception e){return new HttpResult(-1,"");}finally{if(h!=null)h.disconnect();}
    }

    private static String toFriendlyMessage(int code,String raw){
        if("SESSION_EXPIRED".equals(raw))return "Your session has ended. Please sign in again.";
        if(code==-1)return "Unable to connect. Check your internet connection and try again.";
        if(code==401||code==403)return "Please sign in again to continue.";
        if(code==404)return "This content is no longer available.";
        if(code==409)return "This action has already been completed.";
        if(code>=500)return "PRISM is temporarily unavailable. Please try again shortly.";
        try{JSONObject j=new JSONObject(raw);String m=j.optString("message",j.optString("msg",""));if(m.toLowerCase().contains("duplicate"))return "This action has already been completed.";if(m.toLowerCase().contains("row-level security"))return "You do not have permission to do that.";}catch(Exception ignored){}
        return "Something went wrong. Please try again.";
    }

    public static JSONObject obj(String... pairs){JSONObject j=new JSONObject();try{for(int i=0;i+1<pairs.length;i+=2)j.put(pairs[i],pairs[i+1]);}catch(Exception ignored){}return j;}
    public static String q(String value){try{return java.net.URLEncoder.encode(value,"UTF-8");}catch(Exception e){return value;}}
    private static final class HttpResult{final int code;final String body;HttpResult(int c,String b){code=c;body=b;}}
}
