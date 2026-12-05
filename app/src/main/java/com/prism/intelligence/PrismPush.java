package com.prism.intelligence;
import android.content.Context;
import com.google.firebase.messaging.FirebaseMessaging;
public final class PrismPush {
 private PrismPush(){}
 public static void register(Context context){
  Context c=context.getApplicationContext();
  String uid=c.getSharedPreferences(PrismConfig.PREFS,0).getString(PrismConfig.USER_ID,"");
  if(uid.isEmpty())return;
  FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token->{
   if(token==null||token.isEmpty())return;
   String old=c.getSharedPreferences(PrismConfig.PREFS,0).getString("registered_fcm_token","");
   if(token.equals(old))return;
   Runnable save=()->PrismApi.post(c,"prism_device_tokens",PrismApi.obj("user_id",uid,"fcm_token",token,"platform","android"),(ok,r)->{
    if(ok)c.getSharedPreferences(PrismConfig.PREFS,0).edit().putString("registered_fcm_token",token).apply();
   });
   if(!old.isEmpty())PrismApi.delete(c,"prism_device_tokens?fcm_token=eq."+PrismApi.q(old),(ok,r)->save.run());else save.run();
  });
 }
}
