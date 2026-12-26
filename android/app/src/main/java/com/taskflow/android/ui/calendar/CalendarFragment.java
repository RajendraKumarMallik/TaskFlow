package com.taskflow.android.ui.calendar;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.taskflow.android.R;
import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.ui.task.AddEditTaskActivity;
import com.taskflow.android.ui.task.TaskAdapter;
import com.taskflow.android.ui.task.TaskDetailActivity;
import com.taskflow.android.utils.DateUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * CalendarFragment displays a monthly calendar grid with task indicators.
 * Tapping a date filters the RecyclerView below to show only that day's tasks.
 */
public class CalendarFragment extends Fragment implements TaskAdapter.OnTaskClickListener {

    private CalendarViewModel viewModel;
    private TaskAdapter taskAdapter;

    private TextView tvMonthYear;
    private View btnPrevMonth, btnNextMonth;
    private RecyclerView rvCalendarGrid, rvDayTasks;
    private View emptyState;
    private TextView tvSelectedDate;

    private Calendar displayedMonth;
    private LiveData<List<TaskEntity>> currentDayTasksSource;
    private final SimpleDateFormat monthYearFmt =
            new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
    private final SimpleDateFormat dayFmt =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(CalendarViewModel.class);
        displayedMonth = Calendar.getInstance();

        initViews(view);
        setupTaskList();
        setupCalendarNavigation();
        selectDate(Calendar.getInstance()); // today
        updateMonthDisplay();
    }

    private void initViews(View view) {
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        btnPrevMonth = view.findViewById(R.id.btnPrevMonth);
        btnNextMonth = view.findViewById(R.id.btnNextMonth);
        rvCalendarGrid = view.findViewById(R.id.rvCalendarGrid);
        rvDayTasks = view.findViewById(R.id.rvDayTasks);
        emptyState = view.findViewById(R.id.layoutEmptyState);
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
    }

    private void setupTaskList() {
        taskAdapter = new TaskAdapter(this);
        rvDayTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDayTasks.setAdapter(taskAdapter);
        rvDayTasks.setNestedScrollingEnabled(false);
    }

    private void setupCalendarNavigation() {
        btnPrevMonth.setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, -1);
            updateMonthDisplay();
        });
        btnNextMonth.setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, 1);
            updateMonthDisplay();
        });
    }

    private void updateMonthDisplay() {
        tvMonthYear.setText(monthYearFmt.format(displayedMonth.getTime()));
        setupCalendarGrid();
    }

    private void setupCalendarGrid() {
        CalendarGridAdapter gridAdapter = new CalendarGridAdapter(displayedMonth, date -> {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            selectDate(cal);
        });
        rvCalendarGrid.setLayoutManager(
                new androidx.recyclerview.widget.GridLayoutManager(requireContext(), 7));
        rvCalendarGrid.setAdapter(gridAdapter);
    }

    private void selectDate(Calendar cal) {
        String dateStr = dayFmt.format(cal.getTime());
        tvSelectedDate.setText(DateUtils.formatDisplayDate(dateStr));

        if (currentDayTasksSource != null) {
            currentDayTasksSource.removeObservers(getViewLifecycleOwner());
        }
        currentDayTasksSource = viewModel.getTasksForDate(dateStr);
        currentDayTasksSource.observe(getViewLifecycleOwner(), tasks -> {
            if (tasks != null && !tasks.isEmpty()) {
                taskAdapter.submitList(tasks);
                rvDayTasks.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
            } else {
                taskAdapter.submitList(null);
                rvDayTasks.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    // ==================== TaskAdapter.OnTaskClickListener ====================

    @Override
    public void onTaskClick(TaskEntity task) {
        Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
        intent.putExtra("task_id", task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskCheckChanged(TaskEntity task, boolean isChecked) {
        if (isChecked) {
            viewModel.completeTask(task.getId());
        }
    }
}
