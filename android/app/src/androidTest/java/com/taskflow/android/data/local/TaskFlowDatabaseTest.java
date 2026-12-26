package com.taskflow.android.data.local;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.taskflow.android.data.local.dao.CategoryDao;
import com.taskflow.android.data.local.dao.TaskDao;
import com.taskflow.android.data.local.db.TaskFlowDatabase;
import com.taskflow.android.data.local.entity.CategoryEntity;
import com.taskflow.android.data.local.entity.TaskEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Instrumented tests for Room DAOs.
 * Run on a device or emulator with: ./gradlew connectedAndroidTest
 */
@RunWith(AndroidJUnit4.class)
public class TaskFlowDatabaseTest {

    private TaskFlowDatabase db;
    private TaskDao taskDao;
    private CategoryDao categoryDao;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, TaskFlowDatabase.class)
                .allowMainThreadQueries()
                .build();
        taskDao = db.taskDao();
        categoryDao = db.categoryDao();
    }

    @After
    public void closeDb() {
        db.close();
    }

    // ==================== Task CRUD Tests ====================

    @Test
    public void insertAndReadTask() {
        TaskEntity task = createTask("Test Task", "PENDING", "HIGH");
        long id = taskDao.insert(task);

        TaskEntity loaded = taskDao.getTaskByIdSync(id);
        assertNotNull(loaded);
        assertEquals("Test Task", loaded.getTitle());
        assertEquals("HIGH", loaded.getPriority());
        assertEquals("PENDING", loaded.getStatus());
    }

    @Test
    public void updateTask() {
        TaskEntity task = createTask("Original", "PENDING", "LOW");
        long id = taskDao.insert(task);

        TaskEntity loaded = taskDao.getTaskByIdSync(id);
        loaded.setTitle("Updated");
        loaded.setPriority("URGENT");
        taskDao.update(loaded);

        TaskEntity updated = taskDao.getTaskByIdSync(id);
        assertEquals("Updated", updated.getTitle());
        assertEquals("URGENT", updated.getPriority());
    }

    @Test
    public void deleteTask() {
        TaskEntity task = createTask("To Delete", "PENDING", "LOW");
        long id = taskDao.insert(task);
        assertNotNull(taskDao.getTaskByIdSync(id));

        TaskEntity loaded = taskDao.getTaskByIdSync(id);
        taskDao.delete(loaded);
        assertNull(taskDao.getTaskByIdSync(id));
    }

    @Test
    public void getTaskByServerId() {
        TaskEntity task = createTask("Server Task", "PENDING", "MEDIUM");
        task.setServerId(999L);
        taskDao.insert(task);

        TaskEntity found = taskDao.getTaskByServerIdSync(999L);
        assertNotNull(found);
        assertEquals("Server Task", found.getTitle());
    }

    @Test
    public void getPendingSyncTasks_returnsOnlyUnsynced() {
        TaskEntity synced = createTask("Synced", "PENDING", "LOW");
        synced.setSyncStatus("SYNCED");
        taskDao.insert(synced);

        TaskEntity pending = createTask("Pending", "PENDING", "LOW");
        pending.setSyncStatus("PENDING_CREATE");
        taskDao.insert(pending);

        List<TaskEntity> unsyncedTasks = taskDao.getPendingSyncTasksSync();
        assertEquals(1, unsyncedTasks.size());
        assertEquals("Pending", unsyncedTasks.get(0).getTitle());
    }

    @Test
    public void deleteAllTasks_clearsAll() {
        taskDao.insert(createTask("Task 1", "PENDING", "LOW"));
        taskDao.insert(createTask("Task 2", "PENDING", "HIGH"));
        taskDao.deleteAllTasks();

        List<TaskEntity> pending = taskDao.getPendingSyncTasksSync();
        assertTrue(pending.isEmpty());
    }

    // ==================== Category CRUD Tests ====================

    @Test
    public void insertAndReadCategory() {
        CategoryEntity cat = new CategoryEntity();
        cat.setName("Work");
        cat.setColor("#FF0000");
        cat.setSyncStatus("SYNCED");
        long id = categoryDao.insert(cat);

        CategoryEntity loaded = categoryDao.getCategoryByIdSync(id);
        assertNotNull(loaded);
        assertEquals("Work", loaded.getName());
        assertEquals("#FF0000", loaded.getColor());
    }

    @Test
    public void updateCategory() {
        CategoryEntity cat = new CategoryEntity();
        cat.setName("Personal");
        long id = categoryDao.insert(cat);

        CategoryEntity loaded = categoryDao.getCategoryByIdSync(id);
        loaded.setName("Family");
        categoryDao.update(loaded);

        CategoryEntity updated = categoryDao.getCategoryByIdSync(id);
        assertEquals("Family", updated.getName());
    }

    @Test
    public void deleteCategory() {
        CategoryEntity cat = new CategoryEntity();
        cat.setName("Temp");
        long id = categoryDao.insert(cat);

        CategoryEntity loaded = categoryDao.getCategoryByIdSync(id);
        categoryDao.delete(loaded);
        assertNull(categoryDao.getCategoryByIdSync(id));
    }

    // ==================== Helpers ====================

    private TaskEntity createTask(String title, String status, String priority) {
        TaskEntity task = new TaskEntity();
        task.setTitle(title);
        task.setStatus(status);
        task.setPriority(priority);
        task.setCreatedAt(new Date());
        task.setUpdatedAt(new Date());
        task.setSyncStatus("PENDING_CREATE");
        return task;
    }
}
