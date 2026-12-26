package com.taskflow.android.data.repository;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.data.local.dao.CategoryDao;
import com.taskflow.android.data.local.db.TaskFlowDatabase;
import com.taskflow.android.data.local.entity.CategoryEntity;
import com.taskflow.android.data.remote.ApiService;
import com.taskflow.android.data.remote.RetrofitClient;
import com.taskflow.android.data.remote.dto.CategoryRequest;
import com.taskflow.android.data.remote.dto.CategoryResponse;
import com.taskflow.android.utils.NetworkUtils;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryRepository {

    private final CategoryDao categoryDao;
    private final ApiService apiService;
    private final Application application;
    private final ExecutorService executor;

    public CategoryRepository(Application application) {
        TaskFlowDatabase database = TaskFlowDatabase.getInstance(application);
        this.categoryDao = database.categoryDao();
        SessionManager sessionManager = new SessionManager(application);
        this.apiService = RetrofitClient.getInstance(sessionManager).getApiService();
        this.application = application;
        this.executor = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<CategoryEntity>> getAllCategories() {
        refreshCategoriesFromServer();
        return categoryDao.getAllCategories();
    }

    public void createCategory(CategoryEntity category) {
        category.setSyncStatus("PENDING_CREATE");
        executor.execute(() -> {
            long id = categoryDao.insert(category);
            category.setId(id);
            if (NetworkUtils.isNetworkAvailable(application)) {
                syncCreateCategory(category);
            }
        });
    }

    public void updateCategory(CategoryEntity category) {
        category.setSyncStatus("PENDING_UPDATE");
        executor.execute(() -> {
            categoryDao.update(category);
            if (NetworkUtils.isNetworkAvailable(application)) {
                syncUpdateCategory(category);
            }
        });
    }

    public void deleteCategory(long categoryId) {
        executor.execute(() -> {
            CategoryEntity category = categoryDao.getCategoryByIdSync(categoryId);
            if (category != null) {
                if (category.getServerId() != null && category.getServerId() > 0) {
                    apiService.deleteCategory(category.getServerId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(@NonNull Call<Void> call,
                                               @NonNull Response<Void> response) {
                            executor.execute(() -> categoryDao.delete(category));
                        }

                        @Override
                        public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                            executor.execute(() -> categoryDao.delete(category));
                        }
                    });
                } else {
                    categoryDao.delete(category);
                }
            }
        });
    }

    public void refreshCategoriesFromServer() {
        if (!NetworkUtils.isNetworkAvailable(application)) return;

        apiService.getCategories().enqueue(new Callback<List<CategoryResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<CategoryResponse>> call,
                                   @NonNull Response<List<CategoryResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executor.execute(() -> {
                        for (CategoryResponse serverCat : response.body()) {
                            CategoryEntity existing = categoryDao.getCategoryByServerIdSync(serverCat.getId());
                            if (existing != null) {
                                if ("SYNCED".equals(existing.getSyncStatus())) {
                                    existing.setName(serverCat.getName());
                                    existing.setColor(serverCat.getColor());
                                    existing.setIcon(serverCat.getIcon());
                                    categoryDao.update(existing);
                                }
                            } else {
                                CategoryEntity entity = new CategoryEntity();
                                entity.setServerId(serverCat.getId());
                                entity.setName(serverCat.getName());
                                entity.setColor(serverCat.getColor());
                                entity.setIcon(serverCat.getIcon());
                                entity.setSyncStatus("SYNCED");
                                categoryDao.insert(entity);
                            }
                        }
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<CategoryResponse>> call, @NonNull Throwable t) {
                // Use cached data
            }
        });
    }

    public void syncPendingCategories() {
        executor.execute(() -> {
            List<CategoryEntity> pending = categoryDao.getPendingSyncCategoriesSync();
            for (CategoryEntity category : pending) {
                if ("PENDING_CREATE".equals(category.getSyncStatus())) {
                    syncCreateCategory(category);
                } else if ("PENDING_UPDATE".equals(category.getSyncStatus())) {
                    syncUpdateCategory(category);
                }
            }
        });
    }

    private void syncCreateCategory(CategoryEntity category) {
        CategoryRequest request = new CategoryRequest(
                category.getName(), category.getColor(), category.getIcon());
        apiService.createCategory(request).enqueue(new Callback<CategoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoryResponse> call,
                                   @NonNull Response<CategoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executor.execute(() -> {
                        category.setServerId(response.body().getId());
                        category.setSyncStatus("SYNCED");
                        categoryDao.update(category);
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<CategoryResponse> call, @NonNull Throwable t) {
                // Retry on next sync
            }
        });
    }

    private void syncUpdateCategory(CategoryEntity category) {
        if (category.getServerId() == null || category.getServerId() <= 0) return;

        CategoryRequest request = new CategoryRequest(
                category.getName(), category.getColor(), category.getIcon());
        apiService.updateCategory(category.getServerId(), request).enqueue(new Callback<CategoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoryResponse> call,
                                   @NonNull Response<CategoryResponse> response) {
                if (response.isSuccessful()) {
                    executor.execute(() -> {
                        category.setSyncStatus("SYNCED");
                        categoryDao.update(category);
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<CategoryResponse> call, @NonNull Throwable t) {
                // Retry on next sync
            }
        });
    }
}
