package com.taskflow.android.ui.calendar;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.data.repository.TaskRepository;

import java.util.List;

public class CalendarViewModel extends AndroidViewModel {

    private final TaskRepository taskRepository;

    public CalendarViewModel(@NonNull Application application) {
        super(application);
        taskRepository = new TaskRepository(application);
    }

    public LiveData<List<TaskEntity>> getTasksForDate(String date) {
        return taskRepository.getTasksForDate(date);
    }

    public void completeTask(long taskId) {
        taskRepository.completeTask(taskId);
    }
}
