package com.taskflow.android.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.data.repository.TaskRepository;

import java.util.List;

public class HomeViewModel extends AndroidViewModel {

    private final TaskRepository taskRepository;
    private final LiveData<List<TaskEntity>> todayTasks;
    private final LiveData<List<TaskEntity>> allTasks;
    private final LiveData<Integer> totalTasksCount;
    private final LiveData<Integer> completedTasksCount;
    private final LiveData<Integer> pendingTasksCount;
    private final LiveData<Integer> overdueTasksCount;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        taskRepository = new TaskRepository(application);
        todayTasks = taskRepository.getTodayTasks();
        allTasks = taskRepository.getAllTasks();
        totalTasksCount = taskRepository.getTotalTasksCount();
        completedTasksCount = taskRepository.getCompletedTasksCount();
        pendingTasksCount = taskRepository.getPendingTasksCount();
        overdueTasksCount = taskRepository.getOverdueTasksCount();
    }

    public LiveData<List<TaskEntity>> getTodayTasks() {
        return todayTasks;
    }

    public LiveData<List<TaskEntity>> getAllTasks() {
        return allTasks;
    }

    public LiveData<Integer> getTotalTasksCount() {
        return totalTasksCount;
    }

    public LiveData<Integer> getCompletedTasksCount() {
        return completedTasksCount;
    }

    public LiveData<Integer> getPendingTasksCount() {
        return pendingTasksCount;
    }

    public LiveData<Integer> getOverdueTasksCount() {
        return overdueTasksCount;
    }

    public void completeTask(long taskId) {
        taskRepository.completeTask(taskId);
    }

    public void uncompleteTask(long taskId) {
        taskRepository.uncompleteTask(taskId);
    }

    public void refreshTasks() {
        taskRepository.refreshTasksFromServer();
    }
}
