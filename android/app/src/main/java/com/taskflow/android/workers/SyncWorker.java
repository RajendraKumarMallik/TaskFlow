package com.taskflow.android.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.data.repository.CategoryRepository;
import com.taskflow.android.data.repository.TaskRepository;
import com.taskflow.android.utils.NetworkUtils;

public class SyncWorker extends Worker {

    private static final String TAG = "SyncWorker";
    public static final String WORK_NAME = "taskflow_sync_worker";

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Starting sync work...");

        SessionManager sessionManager = new SessionManager(getApplicationContext());
        if (!sessionManager.isLoggedIn()) {
            Log.d(TAG, "User not logged in, skipping sync");
            return Result.success();
        }

        if (!NetworkUtils.isNetworkAvailable(getApplicationContext())) {
            Log.d(TAG, "No network available, retrying later");
            return Result.retry();
        }

        try {
            // Sync pending tasks
            TaskRepository taskRepository = new TaskRepository(
                    (android.app.Application) getApplicationContext());
            taskRepository.syncPendingTasks();
            taskRepository.refreshTasksFromServer();

            // Sync pending categories
            CategoryRepository categoryRepository = new CategoryRepository(
                    (android.app.Application) getApplicationContext());
            categoryRepository.syncPendingCategories();
            categoryRepository.refreshCategoriesFromServer();

            Log.d(TAG, "Sync completed successfully");
            return Result.success();
        } catch (Exception e) {
            Log.e(TAG, "Sync failed", e);
            return Result.retry();
        }
    }
}
