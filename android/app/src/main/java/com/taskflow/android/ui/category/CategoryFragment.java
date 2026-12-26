package com.taskflow.android.ui.category;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.taskflow.android.R;
import com.taskflow.android.data.local.entity.CategoryEntity;

public class CategoryFragment extends Fragment {

    private CategoryViewModel viewModel;
    private CategoryAdapter categoryAdapter;
    private RecyclerView rvCategories;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_categories, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        initViews(view);
        setupRecyclerView();
        observeData();
    }

    private void initViews(View view) {
        rvCategories = view.findViewById(R.id.rvCategories);
        emptyState = view.findViewById(R.id.layoutEmptyState);

        FloatingActionButton fab = view.findViewById(R.id.fabAddCategory);
        fab.setOnClickListener(v -> showAddCategoryDialog());
    }

    private void setupRecyclerView() {
        categoryAdapter = new CategoryAdapter(new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(CategoryEntity category) {
                // Navigate to filtered tasks
            }

            @Override
            public void onCategoryLongClick(CategoryEntity category) {
                showCategoryOptions(category);
            }
        });
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCategories.setAdapter(categoryAdapter);
    }

    private void observeData() {
        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories != null && !categories.isEmpty()) {
                categoryAdapter.submitList(categories);
                rvCategories.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
            } else {
                rvCategories.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showAddCategoryDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_category, null);
        TextInputEditText etName = dialogView.findViewById(R.id.etCategoryName);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Category")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    if (!name.isEmpty()) {
                        viewModel.addCategory(name, "#4CAF50", "category");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCategoryOptions(CategoryEntity category) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(category.getName())
                .setItems(new String[]{"Rename", "Delete"}, (dialog, which) -> {
                    if (which == 0) {
                        showRenameCategoryDialog(category);
                    } else {
                        viewModel.deleteCategory(category.getId());
                    }
                })
                .show();
    }

    private void showRenameCategoryDialog(CategoryEntity category) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_category, null);
        TextInputEditText etName = dialogView.findViewById(R.id.etCategoryName);
        etName.setText(category.getName());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Rename Category")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    if (!name.isEmpty()) {
                        category.setName(name);
                        viewModel.updateCategory(category);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
