package com.nadir.agent;
import android.app.*;import android.content.*;import android.os.*;
public class KeepAlive extends Service {
 static volatile Runnable onStop; static void stop(Context c){try{c.stopService(new Intent(c,KeepAlive.class));}catch(Throwable ignored){}}
 @Override public void onCreate(){super.onCreate();if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel("agent_tasks","مهام الوكيل",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);Notification n=new Notification.Builder(this,"agent_tasks").setContentTitle("وكيل Alameeere").setContentText("المهمة تعمل في الخلفية").setSmallIcon(android.R.drawable.stat_notify_sync).build();startForeground(71,n);}}
 @Override public int onStartCommand(Intent i,int f,int id){return START_NOT_STICKY;} @Override public IBinder onBind(Intent i){return null;}
}
