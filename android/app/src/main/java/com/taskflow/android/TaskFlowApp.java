package com.taskflow.android;

import android.app.Application;

import androidx.work.Constraints;
import androidx.work.Configuration;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.taskflow.android.notifications.NotificationChannelManager;
import com.taskflow.android.workers.SyncWorker;
import com.taskflow.android.utils.Constants;

import java.util.concurrent.TimeUnit;

public class TaskFlowApp extends Application implements Configuration.Provider {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannelManager.createNotificationChannels(this);
        scheduleSyncWorker();
    }

    private void scheduleSyncWorker() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest syncRequest = new PeriodicWorkRequest.Builder(
                SyncWorker.class,
                Constants.SYNC_INTERVAL_MINUTES, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                SyncWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
        );
    }

    @Override
    public Configuration getWorkManagerConfiguration() {
        return new Configuration.Builder()
                .setMinimumLoggingLevel(android.util.Log.INFO)
                .build();
    }
}
