package com.prism.intelligence;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.UUID;
import java.util.concurrent.*;
public final class PrismMediaUploader {
 public interface Callback { void done(boolean ok,String value); }
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private PrismMediaUploader(){}
 public static void upload(Context c,Uri uri,String folder,Callback cb){
  Context app=c.getApplicationContext();
  IO.execute(()->{boolean ok=false;String result="Upload failed.";HttpURLConnection h=null;
   try{
    String boundary="----PRISM"+UUID.randomUUID().toString().replace("-","");
    URL u=new URL("https://api.cloudinary.com/v1_1/"+PrismConfig.CLOUDINARY_CLOUD+"/image/upload");
    h=(HttpURLConnection)u.openConnection();h.setRequestMethod("POST");h.setDoOutput(true);h.setConnectTimeout(20000);h.setReadTimeout(45000);
    h.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
    try(OutputStream out=h.getOutputStream()){
     field(out,boundary,"upload_preset",PrismConfig.CLOUDINARY_PRESET);
     field(out,boundary,"folder",PrismConfig.CLOUDINARY_FOLDER+"/"+folder);
     out.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"prism.jpg\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes("UTF-8"));
     try(InputStream in=app.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
     out.write(("\r\n--"+boundary+"--\r\n").getBytes("UTF-8"));
    }
    int code=h.getResponseCode();InputStream in=code>=200&&code<300?h.getInputStream():h.getErrorStream();ByteArrayOutputStream b=new ByteArrayOutputStream();
    if(in!=null){byte[] x=new byte[2048];int n;while((n=in.read(x))!=-1)b.write(x,0,n);in.close();}
    JSONObject j=new JSONObject(b.toString("UTF-8"));if(code>=200&&code<300){result=j.optString("secure_url","");ok=!result.isEmpty();}else result="Cloudinary rejected the upload. Check the unsigned preset.";
   }catch(Exception e){result="Could not upload image. Check your internet connection.";}finally{if(h!=null)h.disconnect();}
   final boolean success=ok;final String value=result;MAIN.post(()->cb.done(success,value));
  });
 }
 private static void field(OutputStream o,String b,String k,String v)throws Exception{o.write(("--"+b+"\r\nContent-Disposition: form-data; name=\""+k+"\"\r\n\r\n"+v+"\r\n").getBytes("UTF-8"));}
}
