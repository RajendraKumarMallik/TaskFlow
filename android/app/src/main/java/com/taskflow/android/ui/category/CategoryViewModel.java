package com.taskflow.android.ui.category;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.taskflow.android.data.local.entity.CategoryEntity;
import com.taskflow.android.data.repository.CategoryRepository;

import java.util.List;

public class CategoryViewModel extends AndroidViewModel {

    private final CategoryRepository categoryRepository;
    private final LiveData<List<CategoryEntity>> categories;

    public CategoryViewModel(@NonNull Application application) {
        super(application);
        categoryRepository = new CategoryRepository(application);
        categories = categoryRepository.getAllCategories();
    }

    public LiveData<List<CategoryEntity>> getCategories() {
        return categories;
    }

    public void addCategory(String name, String color, String icon) {
        CategoryEntity category = new CategoryEntity();
        category.setName(name);
        category.setColor(color != null ? color : "#4CAF50");
        category.setIcon(icon != null ? icon : "category");
        categoryRepository.createCategory(category);
    }

    public void updateCategory(CategoryEntity category) {
        categoryRepository.updateCategory(category);
    }

    public void deleteCategory(long categoryId) {
        categoryRepository.deleteCategory(categoryId);
    }

    public void refreshCategories() {
        categoryRepository.refreshCategoriesFromServer();
    }
}
