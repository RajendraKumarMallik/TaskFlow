package com.taskflow.android.ui.task;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.android.R;
import com.taskflow.android.data.local.entity.TaskEntity;
import com.taskflow.android.utils.DateUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<TaskEntity> tasks = new ArrayList<>();
    private OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(TaskEntity task);
        void onTaskCheckChanged(TaskEntity task, boolean isChecked);
    }

    public TaskAdapter(OnTaskClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void submitList(List<TaskEntity> newTasks) {
        List<TaskEntity> safeNewTasks = newTasks != null ? newTasks : Collections.emptyList();
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() { return tasks.size(); }

            @Override
            public int getNewListSize() { return safeNewTasks.size(); }

            @Override
            public boolean areItemsTheSame(int oldPos, int newPos) {
                return tasks.get(oldPos).getId() == safeNewTasks.get(newPos).getId();
            }

            @Override
            public boolean areContentsTheSame(int oldPos, int newPos) {
                TaskEntity oldTask = tasks.get(oldPos);
                TaskEntity newTask = safeNewTasks.get(newPos);
                return Objects.equals(oldTask.getTitle(), newTask.getTitle())
                        && Objects.equals(oldTask.getStatus(), newTask.getStatus())
                        && Objects.equals(oldTask.getPriority(), newTask.getPriority());
            }
        });

        tasks = new ArrayList<>(safeNewTasks);
        diffResult.dispatchUpdatesTo(this);
    }

    public TaskEntity getTaskAt(int position) {
        if (position >= 0 && position < tasks.size()) {
            return tasks.get(position);
        }
        return null;
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox cbComplete;
        private final TextView tvTitle;
        private final TextView tvDueDate;
        private final TextView tvCategory;
        private final View priorityIndicator;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbComplete = itemView.findViewById(R.id.cbComplete);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            priorityIndicator = itemView.findViewById(R.id.priorityIndicator);
        }

        void bind(TaskEntity task) {
            tvTitle.setText(task.getTitle());

            // Completed state
            boolean isCompleted = "COMPLETED".equals(task.getStatus());
            cbComplete.setChecked(isCompleted);

            if (isCompleted) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitle.setAlpha(0.6f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTitle.setAlpha(1.0f);
            }

            // Due date
            if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
                tvDueDate.setVisibility(View.VISIBLE);
                String dueText = task.getDueDate();
                if (task.getDueTime() != null && !task.getDueTime().isEmpty()) {
                    dueText += " • " + task.getDueTime();
                }
                tvDueDate.setText(dueText);

                // Overdue styling
                if (DateUtils.isOverdue(task.getDueDate()) && !isCompleted) {
                    tvDueDate.setTextColor(ContextCompat.getColor(itemView.getContext(),
                            R.color.priority_urgent));
                } else {
                    tvDueDate.setTextColor(ContextCompat.getColor(itemView.getContext(),
                            R.color.text_secondary));
                }
            } else {
                tvDueDate.setVisibility(View.GONE);
            }

            // Priority indicator
            int priorityColor = getPriorityColor(task.getPriority());
            priorityIndicator.setBackgroundColor(
                    ContextCompat.getColor(itemView.getContext(), priorityColor));

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTaskClick(task);
            });

            cbComplete.setOnCheckedChangeListener(null); // Prevent callback loops
            cbComplete.setChecked(isCompleted);
            cbComplete.setOnCheckedChangeListener((buttonView, checked) -> {
                if (listener != null) listener.onTaskCheckChanged(task, checked);
            });
        }

        private int getPriorityColor(String priority) {
            if (priority == null) return R.color.priority_medium;
            switch (priority) {
                case "LOW": return R.color.priority_low;
                case "HIGH": return R.color.priority_high;
                case "URGENT": return R.color.priority_urgent;
                case "MEDIUM":
                default: return R.color.priority_medium;
            }
        }
    }
}
