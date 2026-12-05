package com.prism.intelligence;
import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
public class PrismFirebaseMessagingService extends FirebaseMessagingService {
 private static final String CHANNEL="prism_updates_v2";
 @Override public void onNewToken(String token){super.onNewToken(token);PrismPush.register(this);}
 @Override public void onMessageReceived(RemoteMessage m){
  String title=m.getData().get("title"),body=m.getData().get("body");
  if(m.getNotification()!=null){if(title==null)title=m.getNotification().getTitle();if(body==null)body=m.getNotification().getBody();}
  show(title==null?"PRISM":title,body==null?"You have a new update.":body);
 }
 private void show(String title,String body){
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  Uri sound=Uri.parse("android.resource://"+getPackageName()+"/"+R.raw.prism_notify);
  if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(CHANNEL,"PRISM updates",NotificationManager.IMPORTANCE_HIGH);ch.setSound(sound,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build());nm.createNotificationChannel(ch);}
  Intent i=new Intent(this,SplashActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
  PendingIntent pi=PendingIntent.getActivity(this,1001,i,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
  NotificationCompat.Builder b=new NotificationCompat.Builder(this,CHANNEL).setSmallIcon(R.drawable.icon).setContentTitle(title).setContentText(body).setStyle(new NotificationCompat.BigTextStyle().bigText(body)).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_HIGH).setContentIntent(pi);
  NotificationManagerCompat.from(this).notify((int)(System.currentTimeMillis()&0x7fffffff),b.build());
 }
}
