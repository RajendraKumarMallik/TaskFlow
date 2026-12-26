package com.taskflow.android.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Log.d(TAG, "Boot completed, rescheduling reminders");
            // Re-initialize notification channels
            NotificationChannelManager.createNotificationChannels(context);
            // WorkManager will automatically re-enqueue pending work
            // Individual alarms would need to be rescheduled from the database
        }
    }
}
