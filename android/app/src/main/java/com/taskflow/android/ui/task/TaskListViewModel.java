package com.taskflow.android.ui.task;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.data.repository.TaskRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TaskListViewModel extends AndroidViewModel {

    private final TaskRepository taskRepository;
    private final MediatorLiveData<List<TaskEntity>> filteredTasks;
    private final MutableLiveData<String> currentFilter;
    private final MutableLiveData<String> currentSort;
    private final MutableLiveData<String> searchQuery;

    private LiveData<List<TaskEntity>> currentSource;

    public TaskListViewModel(@NonNull Application application) {
        super(application);
        taskRepository = new TaskRepository(application);
        filteredTasks = new MediatorLiveData<>();
        currentFilter = new MutableLiveData<>("ALL");
        currentSort = new MutableLiveData<>("DUE_DATE");
        searchQuery = new MutableLiveData<>("");

        loadTasks();
    }

    private void loadTasks() {
        if (currentSource != null) {
            filteredTasks.removeSource(currentSource);
        }

        currentSource = taskRepository.getAllTasks();
        filteredTasks.addSource(currentSource, tasks -> {
            applyFilterAndSort(tasks);
        });
    }

    public void filter(String status) {
        currentFilter.setValue(status);
        if (currentSource != null) {
            filteredTasks.removeSource(currentSource);
        }

        if ("ALL".equals(status)) {
            currentSource = taskRepository.getAllTasks();
        } else {
            currentSource = taskRepository.getTasksByStatus(status);
        }

        filteredTasks.addSource(currentSource, tasks -> {
            applyFilterAndSort(tasks);
        });
    }

    public void search(String query) {
        searchQuery.setValue(query);
        if (currentSource != null) {
            filteredTasks.removeSource(currentSource);
        }

        if (query == null || query.trim().isEmpty()) {
            loadTasks();
        } else {
            currentSource = taskRepository.searchTasks(query.trim());
            filteredTasks.addSource(currentSource, tasks -> {
                applyFilterAndSort(tasks);
            });
        }
    }

    public void sort(String sortBy) {
        currentSort.setValue(sortBy);
        List<TaskEntity> currentList = filteredTasks.getValue();
        if (currentList != null) {
            applyFilterAndSort(currentList);
        }
    }

    private void applyFilterAndSort(List<TaskEntity> tasks) {
        if (tasks == null) {
            filteredTasks.setValue(new ArrayList<>());
            return;
        }

        List<TaskEntity> sorted = new ArrayList<>(tasks);
        String sortOption = currentSort.getValue();
        if (sortOption == null) sortOption = "DUE_DATE";

        switch (sortOption) {
            case "NEWEST":
                Collections.sort(sorted, (a, b) -> {
                    if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                    if (a.getCreatedAt() == null) return 1;
                    if (b.getCreatedAt() == null) return -1;
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                });
                break;
            case "OLDEST":
                Collections.sort(sorted, (a, b) -> {
                    if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                    if (a.getCreatedAt() == null) return 1;
                    if (b.getCreatedAt() == null) return -1;
                    return a.getCreatedAt().compareTo(b.getCreatedAt());
                });
                break;
            case "PRIORITY":
                Collections.sort(sorted, (a, b) -> {
                    int pa = getPriorityValue(a.getPriority());
                    int pb = getPriorityValue(b.getPriority());
                    return pb - pa; // Higher priority first
                });
                break;
            case "ALPHABETICAL":
                Collections.sort(sorted, (a, b) -> {
                    if (a.getTitle() == null && b.getTitle() == null) return 0;
                    if (a.getTitle() == null) return 1;
                    if (b.getTitle() == null) return -1;
                    return a.getTitle().compareToIgnoreCase(b.getTitle());
                });
                break;
            case "DUE_DATE":
            default:
                Collections.sort(sorted, (a, b) -> {
                    if (a.getDueDate() == null && b.getDueDate() == null) return 0;
                    if (a.getDueDate() == null) return 1;
                    if (b.getDueDate() == null) return -1;
                    return a.getDueDate().compareTo(b.getDueDate());
                });
                break;
        }

        filteredTasks.setValue(sorted);
    }

    private int getPriorityValue(String priority) {
        if (priority == null) return 0;
        switch (priority) {
            case "URGENT": return 4;
            case "HIGH": return 3;
            case "MEDIUM": return 2;
            case "LOW": return 1;
            default: return 0;
        }
    }

    public void completeTask(long taskId) {
        taskRepository.completeTask(taskId);
    }

    public void uncompleteTask(long taskId) {
        taskRepository.uncompleteTask(taskId);
    }

    public void deleteTask(long taskId) {
        taskRepository.deleteTask(taskId);
    }

    public void refreshTasks() {
        taskRepository.refreshTasksFromServer();
    }

    public LiveData<List<TaskEntity>> getFilteredTasks() {
        return filteredTasks;
    }

    public LiveData<String> getCurrentFilter() {
        return currentFilter;
    }

    public LiveData<String> getCurrentSort() {
        return currentSort;
    }
}
