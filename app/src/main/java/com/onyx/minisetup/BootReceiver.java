package com.onyx.minisetup;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            MainActivity.enableOnyxGms();
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(MainActivity::enableOnyxGms, 3000L);
            handler.postDelayed(MainActivity::enableOnyxGms, 8000L);
        }
    }
}
