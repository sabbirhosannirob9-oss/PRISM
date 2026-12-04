package com.prism.intelligence;

import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

public final class PrismNotification {
    private PrismNotification(){}
    public static void createChannel(Context c){
        if(Build.VERSION.SDK_INT>=26){
            Uri sound=Uri.parse("android.resource://"+c.getPackageName()+"/"+R.raw.prism_notify);
            AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
            NotificationChannel ch=new NotificationChannel(PrismConfig.NOTIFICATION_CHANNEL,"PRISM updates",NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Messages, friend requests and social activity");
            ch.setSound(sound,attrs);
            ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }
}
