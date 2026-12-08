package com.nadir.agent; import android.content.*; import android.os.*;
public class BootReceiver extends BroadcastReceiver { @Override public void onReceive(Context c,Intent i){if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())){ /* لا تُستأنف مهام حساسة تلقائياً بعد إعادة التشغيل. */ } } }
