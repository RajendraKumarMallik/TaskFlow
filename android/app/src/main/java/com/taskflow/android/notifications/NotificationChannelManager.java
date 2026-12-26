package com.taskflow.android.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import com.taskflow.android.utils.Constants;

public class NotificationChannelManager {

    public static void createNotificationChannels(Context context) {
        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        // Task Reminders Channel
        NotificationChannel reminderChannel = new NotificationChannel(
                Constants.CHANNEL_REMINDERS,
                "Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
        );
        reminderChannel.setDescription("Notifications for task reminders");
        reminderChannel.enableVibration(true);
        reminderChannel.setShowBadge(true);
        manager.createNotificationChannel(reminderChannel);

        // Sync Channel
        NotificationChannel syncChannel = new NotificationChannel(
                Constants.CHANNEL_SYNC,
                "Sync Notifications",
                NotificationManager.IMPORTANCE_LOW
        );
        syncChannel.setDescription("Notifications for data synchronization");
        syncChannel.setShowBadge(false);
        manager.createNotificationChannel(syncChannel);

        // General Channel
        NotificationChannel generalChannel = new NotificationChannel(
                Constants.CHANNEL_GENERAL,
                "General",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        generalChannel.setDescription("General notifications");
        manager.createNotificationChannel(generalChannel);
    }
}
