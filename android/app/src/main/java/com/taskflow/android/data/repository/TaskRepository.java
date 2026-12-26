package com.taskflow.android.data.repository;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.data.local.dao.TaskDao;
import com.taskflow.android.data.local.db.TaskFlowDatabase;
import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.data.remote.ApiService;
import com.taskflow.android.data.remote.RetrofitClient;
import com.taskflow.android.data.remote.dto.TaskPageResponse;
import com.taskflow.android.data.remote.dto.TaskRequest;
import com.taskflow.android.data.remote.dto.TaskResponse;
import com.taskflow.android.utils.NetworkUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TaskRepository {

    private final TaskDao taskDao;
    private final ApiService apiService;
    private final Application application;
    private final ExecutorService executor;

    public TaskRepository(Application application) {
        TaskFlowDatabase database = TaskFlowDatabase.getInstance(application);
        this.taskDao = database.taskDao();
        SessionManager sessionManager = new SessionManager(application);
        this.apiService = RetrofitClient.getInstance(sessionManager).getApiService();
        this.application = application;
        this.executor = Executors.newFixedThreadPool(4);
    }

    // ==================== Local Operations (Offline-First) ====================

    public LiveData<List<TaskEntity>> getAllTasks() {
        refreshTasksFromServer();
        return taskDao.getAllTasks();
    }

    public LiveData<TaskEntity> getTaskById(long id) {
        return taskDao.getTaskById(id);
    }

    public TaskEntity getTaskByIdSync(long id) {
        return taskDao.getTaskByIdSync(id);
    }

    public LiveData<List<TaskEntity>> getTasksByStatus(String status) {
        return taskDao.getTasksByStatus(status);
    }

    public LiveData<List<TaskEntity>> getTasksByPriority(String priority) {
        return taskDao.getTasksByPriority(priority);
    }

    public LiveData<List<TaskEntity>> getTasksByCategoryId(long categoryId) {
        return taskDao.getTasksByCategoryId(categoryId);
    }

    public LiveData<List<TaskEntity>> searchTasks(String query) {
        return taskDao.searchTasks("%" + query + "%");
    }

    public LiveData<List<TaskEntity>> getTasksForDate(String date) {
        return taskDao.getTasksForDate(date);
    }

    public LiveData<Integer> getCompletedTasksCount() {
        return taskDao.getCompletedTasksCount();
    }

    public LiveData<Integer> getPendingTasksCount() {
        return taskDao.getPendingTasksCount();
    }

    public LiveData<Integer> getOverdueTasksCount() {
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd",
                java.util.Locale.getDefault()).format(new Date());
        return taskDao.getOverdueTasksCount(today);
    }

    public LiveData<Integer> getTodayTasksCount() {
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd",
                java.util.Locale.getDefault()).format(new Date());
        return taskDao.getTodayTasksCount(today);
    }

    public LiveData<Integer> getTotalTasksCount() {
        return taskDao.getTotalTasksCount();
    }

    public LiveData<List<TaskEntity>> getTodayTasks() {
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd",
                java.util.Locale.getDefault()).format(new Date());
        return taskDao.getTasksForDate(today);
    }

    // ==================== Create Task ====================

    public void createTask(TaskEntity task) {
        task.setSyncStatus("PENDING_CREATE");
        task.setLastModifiedLocally(new Date());
        if (task.getCreatedAt() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());

        executor.execute(() -> {
            long id = taskDao.insert(task);
            task.setId(id);
            // Try to sync immediately if network available
            if (NetworkUtils.isNetworkAvailable(application)) {
                syncCreateTask(task);
            }
        });
    }

    // ==================== Update Task ====================

    public void updateTask(TaskEntity task) {
        task.setSyncStatus("PENDING_UPDATE");
        task.setLastModifiedLocally(new Date());
        task.setUpdatedAt(new Date());

        executor.execute(() -> {
            taskDao.update(task);
            if (NetworkUtils.isNetworkAvailable(application)) {
                syncUpdateTask(task);
            }
        });
    }

    // ==================== Delete Task ====================

    public void deleteTask(long taskId) {
        executor.execute(() -> {
            TaskEntity task = taskDao.getTaskByIdSync(taskId);
            if (task != null) {
                if (task.getServerId() != null && task.getServerId() > 0) {
                    // Has server ID - mark for deletion and sync
                    task.setDeleted(true);
                    task.setSyncStatus("PENDING_DELETE");
                    task.setLastModifiedLocally(new Date());
                    taskDao.update(task);
                    if (NetworkUtils.isNetworkAvailable(application)) {
                        syncDeleteTask(task);
                    }
                } else {
                    // Never synced - just delete locally
                    taskDao.delete(task);
                }
            }
        });
    }

    // ==================== Complete Task ====================

    public void completeTask(long taskId) {
        executor.execute(() -> {
            TaskEntity task = taskDao.getTaskByIdSync(taskId);
            if (task != null) {
                task.setStatus("COMPLETED");
                task.setCompletedAt(new Date());
                task.setSyncStatus("PENDING_UPDATE");
                task.setLastModifiedLocally(new Date());
                task.setUpdatedAt(new Date());
                taskDao.update(task);
                if (NetworkUtils.isNetworkAvailable(application)) {
                    if (task.getServerId() != null && task.getServerId() > 0) {
                        apiService.completeTask(task.getServerId()).enqueue(new Callback<TaskResponse>() {
                            @Override
                            public void onResponse(@NonNull Call<TaskResponse> call,
                                                   @NonNull Response<TaskResponse> response) {
                                if (response.isSuccessful()) {
                                    executor.execute(() -> {
                                        task.setSyncStatus("SYNCED");
                                        taskDao.update(task);
                                    });
                                }
                            }

                            @Override
                            public void onFailure(@NonNull Call<TaskResponse> call,
                                                  @NonNull Throwable t) {
                                // Will retry on next sync
                            }
                        });
                    }
                }
            }
        });
    }

    // ==================== Uncomplete Task ====================

    public void uncompleteTask(long taskId) {
        executor.execute(() -> {
            TaskEntity task = taskDao.getTaskByIdSync(taskId);
            if (task != null) {
                task.setStatus("PENDING");
                task.setCompletedAt(null);
                task.setSyncStatus("PENDING_UPDATE");
                task.setLastModifiedLocally(new Date());
                task.setUpdatedAt(new Date());
                taskDao.update(task);
                if (NetworkUtils.isNetworkAvailable(application)) {
                    syncUpdateTask(task);
                }
            }
        });
    }

    // ==================== Sync Operations ====================

    public void refreshTasksFromServer() {
        if (!NetworkUtils.isNetworkAvailable(application)) return;

        Map<String, String> params = new HashMap<>();
        params.put("page", "0");
        params.put("size", "100");
        params.put("sort", "updatedAt,desc");

        apiService.getTasks(params).enqueue(new Callback<TaskPageResponse>() {
            @Override
            public void onResponse(@NonNull Call<TaskPageResponse> call,
                                   @NonNull Response<TaskPageResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executor.execute(() -> {
                        List<TaskResponse> serverTasks = response.body().getContent();
                        if (serverTasks != null) {
                            for (TaskResponse serverTask : serverTasks) {
                                TaskEntity existing = taskDao.getTaskByServerIdSync(serverTask.getId());
                                if (existing != null) {
                                    // Update if server version is newer and no pending local changes
                                    if ("SYNCED".equals(existing.getSyncStatus())) {
                                        updateEntityFromResponse(existing, serverTask);
                                        taskDao.update(existing);
                                    }
                                } else {
                                    // New task from server
                                    TaskEntity entity = createEntityFromResponse(serverTask);
                                    taskDao.insert(entity);
                                }
                            }
                        }
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<TaskPageResponse> call, @NonNull Throwable t) {
                // Silently fail - user can still use cached data
            }
        });
    }

    public void syncPendingTasks() {
        executor.execute(() -> {
            List<TaskEntity> pendingTasks = taskDao.getPendingSyncTasksSync();
            for (TaskEntity task : pendingTasks) {
                switch (task.getSyncStatus()) {
                    case "PENDING_CREATE":
                        syncCreateTask(task);
                        break;
                    case "PENDING_UPDATE":
                        syncUpdateTask(task);
                        break;
                    case "PENDING_DELETE":
                        syncDeleteTask(task);
                        break;
                }
            }
        });
    }

    private void syncCreateTask(TaskEntity task) {
        TaskRequest request = createRequestFromEntity(task);
        apiService.createTask(request).enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(@NonNull Call<TaskResponse> call,
                                   @NonNull Response<TaskResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executor.execute(() -> {
                        task.setServerId(response.body().getId());
                        task.setSyncStatus("SYNCED");
                        taskDao.update(task);
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<TaskResponse> call, @NonNull Throwable t) {
                // Will retry on next sync cycle
            }
        });
    }

    private void syncUpdateTask(TaskEntity task) {
        if (task.getServerId() == null || task.getServerId() <= 0) return;

        TaskRequest request = createRequestFromEntity(task);
        apiService.updateTask(task.getServerId(), request).enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(@NonNull Call<TaskResponse> call,
                                   @NonNull Response<TaskResponse> response) {
                if (response.isSuccessful()) {
                    executor.execute(() -> {
                        task.setSyncStatus("SYNCED");
                        taskDao.update(task);
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<TaskResponse> call, @NonNull Throwable t) {
                // Will retry on next sync cycle
            }
        });
    }

    private void syncDeleteTask(TaskEntity task) {
        if (task.getServerId() == null || task.getServerId() <= 0) {
            executor.execute(() -> taskDao.delete(task));
            return;
        }

        apiService.deleteTask(task.getServerId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                executor.execute(() -> taskDao.delete(task));
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                // Will retry on next sync cycle
            }
        });
    }

    // ==================== Helper Methods ====================

    private TaskRequest createRequestFromEntity(TaskEntity entity) {
        TaskRequest request = new TaskRequest();
        request.setTitle(entity.getTitle());
        request.setDescription(entity.getDescription());
        request.setCategoryId(entity.getCategoryId());
        request.setPriority(entity.getPriority());
        request.setStatus(entity.getStatus());
        request.setDueDate(entity.getDueDate());
        request.setDueTime(entity.getDueTime());
        request.setRecurrenceType(entity.getRecurrenceType());
        request.setRecurrenceValue(entity.getRecurrenceValue());
        return request;
    }

    private TaskEntity createEntityFromResponse(TaskResponse response) {
        TaskEntity entity = new TaskEntity();
        entity.setServerId(response.getId());
        entity.setTitle(response.getTitle());
        entity.setDescription(response.getDescription());
        entity.setCategoryId(response.getCategoryId());
        entity.setPriority(response.getPriority());
        entity.setStatus(response.getStatus());
        entity.setDueDate(response.getDueDate());
        entity.setDueTime(response.getDueTime());
        entity.setRecurrenceType(response.getRecurrenceType());
        entity.setRecurrenceValue(response.getRecurrenceValue());
        entity.setSyncStatus("SYNCED");
        entity.setCreatedAt(new Date());
        entity.setUpdatedAt(new Date());
        return entity;
    }

    private void updateEntityFromResponse(TaskEntity entity, TaskResponse response) {
        entity.setTitle(response.getTitle());
        entity.setDescription(response.getDescription());
        entity.setCategoryId(response.getCategoryId());
        entity.setPriority(response.getPriority());
        entity.setStatus(response.getStatus());
        entity.setDueDate(response.getDueDate());
        entity.setDueTime(response.getDueTime());
        entity.setRecurrenceType(response.getRecurrenceType());
        entity.setRecurrenceValue(response.getRecurrenceValue());
        entity.setSyncStatus("SYNCED");
        entity.setUpdatedAt(new Date());
    }
}
