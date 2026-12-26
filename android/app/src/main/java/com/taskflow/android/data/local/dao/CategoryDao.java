package com.taskflow.android.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.taskflow.android.data.local.entity.CategoryEntity;

import java.util.List;

@Dao
public interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CategoryEntity category);

    @Update
    void update(CategoryEntity category);

    @Delete
    void delete(CategoryEntity category);

    @Query("SELECT * FROM categories ORDER BY name ASC")
    LiveData<List<CategoryEntity>> getAllCategories();

    @Query("SELECT * FROM categories ORDER BY name ASC")
    List<CategoryEntity> getAllCategoriesSync();

    @Query("SELECT * FROM categories WHERE id = :id")
    LiveData<CategoryEntity> getCategoryById(long id);

    @Query("SELECT * FROM categories WHERE id = :id")
    CategoryEntity getCategoryByIdSync(long id);

    @Query("SELECT * FROM categories WHERE serverId = :serverId")
    CategoryEntity getCategoryByServerIdSync(long serverId);

    @Query("SELECT * FROM categories WHERE syncStatus != 'SYNCED'")
    List<CategoryEntity> getPendingSyncCategoriesSync();

    @Query("DELETE FROM categories")
    void deleteAllCategories();

    @Query("SELECT COUNT(*) FROM categories")
    LiveData<Integer> getCategoryCount();
}
