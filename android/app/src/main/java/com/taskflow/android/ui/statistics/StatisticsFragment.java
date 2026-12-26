package com.taskflow.android.ui.statistics;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.taskflow.android.R;
import com.taskflow.android.ui.home.HomeViewModel;

public class StatisticsFragment extends Fragment {

    private HomeViewModel viewModel;
    private TextView tvTotalTasks, tvCompletedTasks, tvPendingTasks, tvOverdueTasks,
            tvCompletionRate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        initViews(view);
        observeData();
    }

    private void initViews(View view) {
        tvTotalTasks = view.findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = view.findViewById(R.id.tvCompletedTasks);
        tvPendingTasks = view.findViewById(R.id.tvPendingTasks);
        tvOverdueTasks = view.findViewById(R.id.tvOverdueTasks);
        tvCompletionRate = view.findViewById(R.id.tvCompletionRate);
    }

    private void observeData() {
        viewModel.getTotalTasksCount().observe(getViewLifecycleOwner(), total -> {
            tvTotalTasks.setText(String.valueOf(total != null ? total : 0));
            updateCompletionRate();
        });

        viewModel.getCompletedTasksCount().observe(getViewLifecycleOwner(), completed -> {
            tvCompletedTasks.setText(String.valueOf(completed != null ? completed : 0));
            updateCompletionRate();
        });

        viewModel.getPendingTasksCount().observe(getViewLifecycleOwner(), pending ->
                tvPendingTasks.setText(String.valueOf(pending != null ? pending : 0)));

        viewModel.getOverdueTasksCount().observe(getViewLifecycleOwner(), overdue ->
                tvOverdueTasks.setText(String.valueOf(overdue != null ? overdue : 0)));
    }

    private void updateCompletionRate() {
        Integer total = viewModel.getTotalTasksCount().getValue();
        Integer completed = viewModel.getCompletedTasksCount().getValue();

        if (total != null && total > 0 && completed != null) {
            int rate = (int) ((completed * 100.0) / total);
            tvCompletionRate.setText(rate + "%");
        } else {
            tvCompletionRate.setText("0%");
        }
    }
}
