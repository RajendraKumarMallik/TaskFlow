package com.taskflow.android.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.taskflow.android.data.local.entity.TaskEntity;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TaskEntity task);

    @Update
    void update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    // ==================== LiveData Queries (UI-facing) ====================

    @Query("SELECT * FROM tasks WHERE isDeleted = 0 ORDER BY dueDate ASC")
    LiveData<List<TaskEntity>> getAllTasks();

    @Query("SELECT * FROM tasks WHERE id = :id")
    LiveData<TaskEntity> getTaskById(long id);

    @Query("SELECT * FROM tasks WHERE status = :status AND isDeleted = 0 ORDER BY dueDate ASC")
    LiveData<List<TaskEntity>> getTasksByStatus(String status);

    @Query("SELECT * FROM tasks WHERE priority = :priority AND isDeleted = 0 ORDER BY dueDate ASC")
    LiveData<List<TaskEntity>> getTasksByPriority(String priority);

    @Query("SELECT * FROM tasks WHERE categoryId = :categoryId AND isDeleted = 0 ORDER BY dueDate ASC")
    LiveData<List<TaskEntity>> getTasksByCategoryId(long categoryId);

    @Query("SELECT * FROM tasks WHERE (title LIKE :query OR description LIKE :query) AND isDeleted = 0 ORDER BY dueDate ASC")
    LiveData<List<TaskEntity>> searchTasks(String query);

    @Query("SELECT * FROM tasks WHERE dueDate = :date AND isDeleted = 0 ORDER BY dueTime ASC")
    LiveData<List<TaskEntity>> getTasksForDate(String date);

    // ==================== Count Queries ====================

    @Query("SELECT COUNT(*) FROM tasks WHERE isDeleted = 0")
    LiveData<Integer> getTotalTasksCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'COMPLETED' AND isDeleted = 0")
    LiveData<Integer> getCompletedTasksCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE status != 'COMPLETED' AND isDeleted = 0")
    LiveData<Integer> getPendingTasksCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate < :today AND status != 'COMPLETED' AND isDeleted = 0")
    LiveData<Integer> getOverdueTasksCount(String today);

    @Query("SELECT COUNT(*) FROM tasks WHERE dueDate = :today AND isDeleted = 0")
    LiveData<Integer> getTodayTasksCount(String today);

    // ==================== Sync Queries (Background thread) ====================

    @Query("SELECT * FROM tasks WHERE id = :id")
    TaskEntity getTaskByIdSync(long id);

    @Query("SELECT * FROM tasks WHERE serverId = :serverId")
    TaskEntity getTaskByServerIdSync(long serverId);

    @Query("SELECT * FROM tasks WHERE syncStatus != 'SYNCED'")
    List<TaskEntity> getPendingSyncTasksSync();

    @Query("DELETE FROM tasks")
    void deleteAllTasks();
}
