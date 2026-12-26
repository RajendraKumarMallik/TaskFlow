package com.taskflow.android.ui.task;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.data.repository.TaskRepository;
import com.taskflow.android.utils.Resource;

import java.util.Date;

public class AddEditTaskViewModel extends AndroidViewModel {

    private final TaskRepository taskRepository;
    private final MutableLiveData<Resource<Boolean>> saveResult = new MutableLiveData<>();

    public AddEditTaskViewModel(@NonNull Application application) {
        super(application);
        taskRepository = new TaskRepository(application);
    }

    public void createTask(String title, String description, Long categoryId,
                           String priority, String dueDate, String dueTime,
                           String recurrenceType, String recurrenceValue) {
        if (title == null || title.trim().isEmpty()) {
            saveResult.setValue(Resource.error("Title is required", false));
            return;
        }

        TaskEntity task = new TaskEntity();
        task.setTitle(title.trim());
        task.setDescription(description);
        task.setCategoryId(categoryId);
        task.setPriority(priority != null ? priority : "MEDIUM");
        task.setStatus("PENDING");
        task.setDueDate(dueDate);
        task.setDueTime(dueTime);
        task.setRecurrenceType(recurrenceType);
        task.setRecurrenceValue(recurrenceValue);
        task.setDeleted(false);
        task.setCreatedAt(new Date());
        task.setUpdatedAt(new Date());

        taskRepository.createTask(task);
        saveResult.setValue(Resource.success(true));
    }

    public void updateTask(long taskId, String title, String description, Long categoryId,
                           String priority, String status, String dueDate, String dueTime,
                           String recurrenceType, String recurrenceValue) {
        if (title == null || title.trim().isEmpty()) {
            saveResult.setValue(Resource.error("Title is required", false));
            return;
        }

        new Thread(() -> {
            TaskEntity task = taskRepository.getTaskByIdSync(taskId);
            if (task == null) {
                task = new TaskEntity();
                task.setId(taskId);
                task.setCreatedAt(new Date());
            }

            task.setTitle(title.trim());
            task.setDescription(description);
            if (categoryId != null) task.setCategoryId(categoryId);
            task.setPriority(priority != null ? priority : "MEDIUM");
            if (status != null) task.setStatus(status);
            task.setDueDate(dueDate);
            task.setDueTime(dueTime);
            if (recurrenceType != null) task.setRecurrenceType(recurrenceType);
            if (recurrenceValue != null) task.setRecurrenceValue(recurrenceValue);

            taskRepository.updateTask(task);
            saveResult.postValue(Resource.success(true));
        }).start();
    }

    public LiveData<TaskEntity> getTask(long taskId) {
        return taskRepository.getTaskById(taskId);
    }

    public LiveData<Resource<Boolean>> getSaveResult() {
        return saveResult;
    }
}
