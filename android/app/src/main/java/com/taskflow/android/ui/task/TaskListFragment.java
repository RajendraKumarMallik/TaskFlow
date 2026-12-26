package com.taskflow.android.ui.task;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.taskflow.android.R;
import com.taskflow.android.data.local.entity.TaskEntity;

public class TaskListFragment extends Fragment implements TaskAdapter.OnTaskClickListener {

    private TaskListViewModel viewModel;
    private TaskAdapter taskAdapter;
    private RecyclerView rvTasks;
    private SwipeRefreshLayout swipeRefresh;
    private ChipGroup chipGroupFilter;
    private View emptyState;
    private SearchView searchView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);
        return inflater.inflate(R.layout.fragment_task_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(TaskListViewModel.class);

        initViews(view);
        setupRecyclerView();
        setupFilterChips();
        setupSwipeRefresh();
        setupSwipeToDelete();
        observeData();
    }

    private void initViews(View view) {
        rvTasks = view.findViewById(R.id.rvTasks);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        chipGroupFilter = view.findViewById(R.id.chipGroupFilter);
        emptyState = view.findViewById(R.id.layoutEmptyState);
    }

    private void setupRecyclerView() {
        taskAdapter = new TaskAdapter(this);
        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTasks.setAdapter(taskAdapter);
    }

    private void setupFilterChips() {
        chipGroupFilter.removeAllViews();
        String[] filters = {"All", "Pending", "In Progress", "Completed"};
        String[] filterValues = {"ALL", "PENDING", "IN_PROGRESS", "COMPLETED"};

        for (int i = 0; i < filters.length; i++) {
            Chip chip = new Chip(requireContext());
            chip.setText(filters[i]);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            int index = i;
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    viewModel.filter(filterValues[index]);
                }
            });
            chipGroupFilter.addView(chip);
        }
        chipGroupFilter.setSingleSelection(true);
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(() -> {
            viewModel.refreshTasks();
            swipeRefresh.setRefreshing(false);
        });
        swipeRefresh.setColorSchemeResources(R.color.primary);
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                TaskEntity task = taskAdapter.getTaskAt(position);
                if (task == null) return;

                if (direction == ItemTouchHelper.RIGHT) {
                    // Swipe right to complete
                    viewModel.completeTask(task.getId());
                    Snackbar.make(rvTasks, "Task completed", Snackbar.LENGTH_SHORT)
                            .setAction("Undo", v -> viewModel.uncompleteTask(task.getId()))
                            .show();
                } else {
                    // Swipe left to delete
                    viewModel.deleteTask(task.getId());
                    Snackbar.make(rvTasks, "Task deleted", Snackbar.LENGTH_SHORT).show();
                }
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(rvTasks);
    }

    private void observeData() {
        viewModel.getFilteredTasks().observe(getViewLifecycleOwner(), tasks -> {
            if (tasks != null && !tasks.isEmpty()) {
                taskAdapter.submitList(tasks);
                rvTasks.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
            } else {
                taskAdapter.submitList(tasks);
                rvTasks.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_task_list, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint("Search tasks...");
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        viewModel.search(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        viewModel.search(newText);
                        return true;
                    }
                });
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_due_date) {
            viewModel.sort("DUE_DATE");
            return true;
        } else if (id == R.id.sort_priority) {
            viewModel.sort("PRIORITY");
            return true;
        } else if (id == R.id.sort_newest) {
            viewModel.sort("NEWEST");
            return true;
        } else if (id == R.id.sort_oldest) {
            viewModel.sort("OLDEST");
            return true;
        } else if (id == R.id.sort_alphabetical) {
            viewModel.sort("ALPHABETICAL");
            return true;
        }
        return super.onOptionsItemSelected(item);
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
