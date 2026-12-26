package com.taskflow.android.ui.task;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.taskflow.android.R;
import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.data.repository.TaskRepository;

public class TaskDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvDescription, tvStatus, tvPriority, tvDueDate, tvDueTime,
            tvCreatedAt, tvCategory;
    private MaterialButton btnComplete, btnEdit, btnDelete;
    private long taskId;
    private TaskEntity currentTask;
    private TaskRepository taskRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        taskId = getIntent().getLongExtra("task_id", -1);
        if (taskId == -1) {
            finish();
            return;
        }

        taskRepository = new TaskRepository(getApplication());

        initViews();
        setupToolbar();
        loadTask();
        setupButtons();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvStatus = findViewById(R.id.tvStatus);
        tvPriority = findViewById(R.id.tvPriority);
        tvDueDate = findViewById(R.id.tvDueDate);
        tvDueTime = findViewById(R.id.tvDueTime);
        tvCreatedAt = findViewById(R.id.tvCreatedAt);
        btnComplete = findViewById(R.id.btnComplete);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Task Details");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadTask() {
        taskRepository.getTaskById(taskId).observe(this, task -> {
            if (task != null) {
                populateUI(task);
            }
        });
    }

    private void populateUI(TaskEntity task) {
        this.currentTask = task;
        tvTitle.setText(task.getTitle());

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            tvDescription.setText(task.getDescription());
            tvDescription.setVisibility(View.VISIBLE);
        } else {
            tvDescription.setVisibility(View.GONE);
        }

        tvStatus.setText(formatStatus(task.getStatus()));
        tvPriority.setText(task.getPriority());

        if (task.getDueDate() != null) {
            tvDueDate.setText(task.getDueDate());
            tvDueDate.setVisibility(View.VISIBLE);
        }

        if (task.getDueTime() != null) {
            tvDueTime.setText(task.getDueTime());
            tvDueTime.setVisibility(View.VISIBLE);
        }

        if (task.getCreatedAt() != null) {
            tvCreatedAt.setText(com.taskflow.android.utils.DateUtils.formatDateTime(task.getCreatedAt()));
        }

        boolean isCompleted = "COMPLETED".equals(task.getStatus());
        btnComplete.setText(isCompleted ? "Mark Pending" : "Complete");
    }

    private String formatStatus(String status) {
        if (status == null) return "Pending";
        switch (status) {
            case "PENDING": return "Pending";
            case "IN_PROGRESS": return "In Progress";
            case "COMPLETED": return "Completed";
            case "CANCELLED": return "Cancelled";
            default: return status;
        }
    }

    private void setupButtons() {
        btnComplete.setOnClickListener(v -> {
            if (currentTask != null) {
                if ("COMPLETED".equals(currentTask.getStatus())) {
                    taskRepository.uncompleteTask(taskId);
                } else {
                    taskRepository.completeTask(taskId);
                }
            }
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            intent.putExtra("task_id", taskId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Delete Task")
                    .setMessage("Are you sure you want to delete this task?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        taskRepository.deleteTask(taskId);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
}
