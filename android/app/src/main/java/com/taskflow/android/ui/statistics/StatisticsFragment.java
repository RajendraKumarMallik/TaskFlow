package com.taskflow.android.ui.statistics;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.taskflow.android.R;
import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.ui.home.HomeViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StatisticsFragment extends Fragment {

    private HomeViewModel viewModel;
    private TextView tvTotalTasks, tvCompletedTasks, tvPendingTasks, tvOverdueTasks,
            tvCompletionRate;
    private LinearProgressIndicator progressCompletion;
    private PieChart pieChartStatus;
    private BarChart barChartPriority;

    private int textColor;
    private int secondaryTextColor;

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

        resolveThemeColors();
        initViews(view);
        setupStatusPieChart();
        setupPriorityBarChart();
        observeData();
    }

    private void resolveThemeColors() {
        TypedValue tv = new TypedValue();
        if (requireContext().getTheme().resolveAttribute(
                com.google.android.material.R.attr.colorOnSurface, tv, true)) {
            textColor = tv.resourceId != 0
                    ? ContextCompat.getColor(requireContext(), tv.resourceId)
                    : tv.data;
        } else {
            textColor = Color.BLACK;
        }

        if (requireContext().getTheme().resolveAttribute(
                android.R.attr.textColorSecondary, tv, true)) {
            secondaryTextColor = tv.resourceId != 0
                    ? ContextCompat.getColor(requireContext(), tv.resourceId)
                    : tv.data;
        } else {
            secondaryTextColor = Color.GRAY;
        }
    }

    private void initViews(View view) {
        tvTotalTasks = view.findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = view.findViewById(R.id.tvCompletedTasks);
        tvPendingTasks = view.findViewById(R.id.tvPendingTasks);
        tvOverdueTasks = view.findViewById(R.id.tvOverdueTasks);
        tvCompletionRate = view.findViewById(R.id.tvCompletionRate);
        progressCompletion = view.findViewById(R.id.progressCompletion);
        pieChartStatus = view.findViewById(R.id.pieChartStatus);
        barChartPriority = view.findViewById(R.id.barChartPriority);
    }

    private void setupStatusPieChart() {
        pieChartStatus.getDescription().setEnabled(false);
        pieChartStatus.setUsePercentValues(false);
        pieChartStatus.setDrawHoleEnabled(true);
        pieChartStatus.setHoleColor(Color.TRANSPARENT);
        pieChartStatus.setHoleRadius(58f);
        pieChartStatus.setTransparentCircleRadius(62f);
        pieChartStatus.setDrawCenterText(true);
        pieChartStatus.setCenterTextColor(textColor);
        pieChartStatus.setCenterTextSize(15f);
        pieChartStatus.setDrawEntryLabels(false);
        pieChartStatus.setRotationEnabled(true);
        pieChartStatus.setHighlightPerTapEnabled(true);
        pieChartStatus.setNoDataText("Add tasks to see status breakdown");
        pieChartStatus.setNoDataTextColor(secondaryTextColor);
        pieChartStatus.setExtraOffsets(8f, 8f, 8f, 8f);

        Legend legend = pieChartStatus.getLegend();
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setTextColor(textColor);
        legend.setTextSize(12f);
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setXEntrySpace(14f);
    }

    private void setupPriorityBarChart() {
        barChartPriority.getDescription().setEnabled(false);
        barChartPriority.setDrawGridBackground(false);
        barChartPriority.setDrawBarShadow(false);
        barChartPriority.setDrawValueAboveBar(true);
        barChartPriority.setPinchZoom(false);
        barChartPriority.setDoubleTapToZoomEnabled(false);
        barChartPriority.setScaleEnabled(false);
        barChartPriority.setFitBars(true);
        barChartPriority.getLegend().setEnabled(false);
        barChartPriority.setNoDataText("Add tasks to see priority distribution");
        barChartPriority.setNoDataTextColor(secondaryTextColor);
        barChartPriority.setExtraBottomOffset(6f);

        String[] labels = {"Low", "Medium", "High", "Urgent"};
        XAxis xAxis = barChartPriority.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(labels.length);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextColor(textColor);
        xAxis.setTextSize(12f);

        YAxis leftAxis = barChartPriority.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setGranularity(1f);
        leftAxis.setTextColor(secondaryTextColor);
        leftAxis.setGridColor(Color.argb(40, 128, 128, 128));
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        });

        barChartPriority.getAxisRight().setEnabled(false);
    }

    private void observeData() {
        viewModel.getTotalTasksCount().observe(getViewLifecycleOwner(), total -> {
            tvTotalTasks.setText(String.valueOf(total != null ? total : 0));
            updateSummaryAndPieChart();
        });

        viewModel.getCompletedTasksCount().observe(getViewLifecycleOwner(), completed -> {
            tvCompletedTasks.setText(String.valueOf(completed != null ? completed : 0));
            updateSummaryAndPieChart();
        });

        viewModel.getPendingTasksCount().observe(getViewLifecycleOwner(), pending -> {
            tvPendingTasks.setText(String.valueOf(pending != null ? pending : 0));
            updateSummaryAndPieChart();
        });

        viewModel.getOverdueTasksCount().observe(getViewLifecycleOwner(), overdue -> {
            tvOverdueTasks.setText(String.valueOf(overdue != null ? overdue : 0));
            updateSummaryAndPieChart();
        });

        viewModel.getAllTasks().observe(getViewLifecycleOwner(), this::updatePriorityBarChart);
    }

    private void updateSummaryAndPieChart() {
        int total = safeInt(viewModel.getTotalTasksCount().getValue());
        int completed = safeInt(viewModel.getCompletedTasksCount().getValue());
        int pendingTotal = safeInt(viewModel.getPendingTasksCount().getValue());
        int overdue = safeInt(viewModel.getOverdueTasksCount().getValue());

        int rate = total > 0 ? (int) Math.round((completed * 100.0) / total) : 0;
        tvCompletionRate.setText(String.format(Locale.getDefault(), "%d%%", rate));
        progressCompletion.setProgressCompat(rate, true);

        if (total == 0) {
            pieChartStatus.clear();
            pieChartStatus.invalidate();
            return;
        }

        int onTrackPending = Math.max(0, pendingTotal - overdue);
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        if (completed > 0) {
            entries.add(new PieEntry(completed, "Completed"));
            colors.add(ContextCompat.getColor(requireContext(), R.color.priority_low));
        }
        if (onTrackPending > 0) {
            entries.add(new PieEntry(onTrackPending, "Pending"));
            colors.add(ContextCompat.getColor(requireContext(), R.color.priority_high));
        }
        if (overdue > 0) {
            entries.add(new PieEntry(overdue, "Overdue"));
            colors.add(ContextCompat.getColor(requireContext(), R.color.priority_urgent));
        }

        if (entries.isEmpty()) {
            pieChartStatus.clear();
            pieChartStatus.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(6f);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(13f);
        data.setValueTextColor(Color.WHITE);
        data.setValueFormatter(new IntValueFormatter());

        pieChartStatus.setData(data);
        pieChartStatus.setCenterText(String.format(Locale.getDefault(), "%d%%\nDone", rate));
        pieChartStatus.animateY(600);
        pieChartStatus.invalidate();
    }

    private void updatePriorityBarChart(@Nullable List<TaskEntity> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            barChartPriority.clear();
            barChartPriority.invalidate();
            return;
        }

        int low = 0, medium = 0, high = 0, urgent = 0;
        for (TaskEntity task : tasks) {
            String priority = task.getPriority() != null ? task.getPriority().toUpperCase(Locale.ROOT) : "MEDIUM";
            switch (priority) {
                case "LOW":
                    low++;
                    break;
                case "HIGH":
                    high++;
                    break;
                case "URGENT":
                    urgent++;
                    break;
                default:
                    medium++;
                    break;
            }
        }

        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, low));
        entries.add(new BarEntry(1f, medium));
        entries.add(new BarEntry(2f, high));
        entries.add(new BarEntry(3f, urgent));

        BarDataSet dataSet = new BarDataSet(entries, "Tasks by Priority");
        dataSet.setColors(
                ContextCompat.getColor(requireContext(), R.color.priority_low),
                ContextCompat.getColor(requireContext(), R.color.priority_medium),
                ContextCompat.getColor(requireContext(), R.color.priority_high),
                ContextCompat.getColor(requireContext(), R.color.priority_urgent)
        );
        dataSet.setValueTextColor(textColor);
        dataSet.setValueTextSize(12f);
        dataSet.setValueFormatter(new IntValueFormatter());

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);

        int maxVal = Math.max(Math.max(low, medium), Math.max(high, urgent));
        barChartPriority.getAxisLeft().setAxisMaximum(Math.max(4f, maxVal + 1f));
        barChartPriority.setData(data);
        barChartPriority.animateY(600);
        barChartPriority.invalidate();
    }

    private static int safeInt(@Nullable Integer value) {
        return value != null ? value : 0;
    }

    private static class IntValueFormatter extends ValueFormatter {
        @Override
        public String getFormattedValue(float value) {
            int intVal = Math.round(value);
            return intVal == 0 ? "" : String.valueOf(intVal);
        }
    }
}
