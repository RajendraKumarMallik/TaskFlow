package com.taskflow.android.ui.task;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.taskflow.android.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etDueDate, etDueTime;
    private ChipGroup chipGroupPriority;
    private MaterialButton btnSave;
    private AddEditTaskViewModel viewModel;

    private String selectedPriority = "MEDIUM";
    private String selectedDueDate = null;
    private String selectedDueTime = null;
    private long editTaskId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        viewModel = new ViewModelProvider(this).get(AddEditTaskViewModel.class);

        editTaskId = getIntent().getLongExtra("task_id", -1);
        isEditMode = editTaskId != -1;

        initViews();
        setupToolbar();
        setupPriorityChips();
        setupDateTimePickers();
        setupSaveButton();

        if (isEditMode) {
            loadTaskForEditing();
        }

        observeViewModel();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDueDate = findViewById(R.id.etDueDate);
        etDueTime = findViewById(R.id.etDueTime);
        chipGroupPriority = findViewById(R.id.chipGroupPriority);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? "Edit Task" : "Add Task");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupPriorityChips() {
        chipGroupPriority.removeAllViews();
        String[] priorities = {"Low", "Medium", "High", "Urgent"};
        String[] priorityValues = {"LOW", "MEDIUM", "HIGH", "URGENT"};

        for (int i = 0; i < priorities.length; i++) {
            Chip chip = new Chip(this);
            chip.setText(priorities[i]);
            chip.setTag(priorityValues[i]);
            chip.setCheckable(true);
            chip.setChecked(i == 1); // Medium default
            int index = i;
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedPriority = priorityValues[index];
                }
            });
            chipGroupPriority.addView(chip);
        }
        chipGroupPriority.setSingleSelection(true);
    }

    private void setupDateTimePickers() {
        etDueDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select due date")
                    .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDueDate = sdf.format(new Date(selection));
                SimpleDateFormat displaySdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                etDueDate.setText(displaySdf.format(new Date(selection)));
            });

            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });

        etDueTime.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_12H)
                    .setHour(now.get(Calendar.HOUR_OF_DAY))
                    .setMinute(now.get(Calendar.MINUTE))
                    .setTitleText("Select due time")
                    .build();

            timePicker.addOnPositiveButtonClickListener(dialog -> {
                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();
                selectedDueTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);

                String amPm = hour >= 12 ? "PM" : "AM";
                int displayHour = hour > 12 ? hour - 12 : (hour == 0 ? 12 : hour);
                etDueTime.setText(String.format(Locale.getDefault(),
                        "%d:%02d %s", displayHour, minute, amPm));
            });

            timePicker.show(getSupportFragmentManager(), "TIME_PICKER");
        });
    }

    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String description = etDescription.getText() != null ?
                    etDescription.getText().toString().trim() : "";

            if (title.isEmpty()) {
                TextInputLayout tilTitle = findViewById(R.id.tilTitle);
                tilTitle.setError("Title is required");
                return;
            }

            if (isEditMode) {
                viewModel.updateTask(editTaskId, title, description, null,
                        selectedPriority, null, selectedDueDate, selectedDueTime,
                        null, null);
            } else {
                viewModel.createTask(title, description, null,
                        selectedPriority, selectedDueDate, selectedDueTime,
                        null, null);
            }
        });
    }

    private void loadTaskForEditing() {
        viewModel.getTask(editTaskId).observe(this, task -> {
            if (task != null) {
                etTitle.setText(task.getTitle());
                etDescription.setText(task.getDescription());
                selectedDueDate = task.getDueDate();
                selectedDueTime = task.getDueTime();
                selectedPriority = task.getPriority() != null ? task.getPriority() : "MEDIUM";

                for (int i = 0; i < chipGroupPriority.getChildCount(); i++) {
                    View child = chipGroupPriority.getChildAt(i);
                    if (child instanceof Chip && selectedPriority.equals(child.getTag())) {
                        ((Chip) child).setChecked(true);
                        break;
                    }
                }

                if (task.getDueDate() != null) etDueDate.setText(task.getDueDate());
                if (task.getDueTime() != null) etDueTime.setText(task.getDueTime());
            }
        });
    }

    private void observeViewModel() {
        viewModel.getSaveResult().observe(this, result -> {
            switch (result.getStatus()) {
                case SUCCESS:
                    Toast.makeText(this,
                            isEditMode ? "Task updated" : "Task created",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    break;
                case ERROR:
                    Toast.makeText(this, result.getMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }
}
