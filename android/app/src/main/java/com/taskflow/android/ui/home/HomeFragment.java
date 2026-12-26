package com.taskflow.android.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.android.R;
import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.ui.task.AddEditTaskActivity;
import com.taskflow.android.ui.task.TaskAdapter;
import com.taskflow.android.ui.task.TaskDetailActivity;
import com.taskflow.android.utils.DateUtils;

public class HomeFragment extends Fragment implements TaskAdapter.OnTaskClickListener {

    private HomeViewModel viewModel;
    private TaskAdapter taskAdapter;
    private TextView tvGreeting, tvDate, tvTotalCount, tvCompletedCount,
            tvPendingCount, tvOverdueCount;
    private RecyclerView rvTodayTasks;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        initViews(view);
        setupRecyclerView();
        observeData();
    }

    private void initViews(View view) {
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvDate = view.findViewById(R.id.tvDate);
        tvTotalCount = view.findViewById(R.id.tvTotalCount);
        tvCompletedCount = view.findViewById(R.id.tvCompletedCount);
        tvPendingCount = view.findViewById(R.id.tvPendingCount);
        tvOverdueCount = view.findViewById(R.id.tvOverdueCount);
        rvTodayTasks = view.findViewById(R.id.rvTodayTasks);
        emptyState = view.findViewById(R.id.layoutEmptyState);

        // Set greeting
        SessionManager sessionManager = new SessionManager(requireContext());
        String userName = sessionManager.getUserName();
        String greeting = DateUtils.getGreeting();
        tvGreeting.setText(userName != null && !userName.isEmpty()
                ? greeting + ", " + userName + "!"
                : greeting + "!");

        tvDate.setText(DateUtils.getTodayDateFormatted());
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(this);
        rvTodayTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTodayTasks.setAdapter(taskAdapter);
        rvTodayTasks.setNestedScrollingEnabled(false);
    }

    private void observeData() {
        viewModel.getTodayTasks().observe(getViewLifecycleOwner(), tasks -> {
            if (tasks != null && !tasks.isEmpty()) {
                taskAdapter.submitList(tasks);
                rvTodayTasks.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
            } else {
                rvTodayTasks.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getTotalTasksCount().observe(getViewLifecycleOwner(), count ->
                tvTotalCount.setText(String.valueOf(count != null ? count : 0)));

        viewModel.getCompletedTasksCount().observe(getViewLifecycleOwner(), count ->
                tvCompletedCount.setText(String.valueOf(count != null ? count : 0)));

        viewModel.getPendingTasksCount().observe(getViewLifecycleOwner(), count ->
                tvPendingCount.setText(String.valueOf(count != null ? count : 0)));

        viewModel.getOverdueTasksCount().observe(getViewLifecycleOwner(), count ->
                tvOverdueCount.setText(String.valueOf(count != null ? count : 0)));
    }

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
        } else {
            viewModel.uncompleteTask(task.getId());
        }
    }
}
