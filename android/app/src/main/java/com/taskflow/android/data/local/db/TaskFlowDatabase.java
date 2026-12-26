package com.taskflow.android.data.local.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.taskflow.android.data.local.converter.DateConverter;
import com.taskflow.android.data.local.dao.CategoryDao;
import com.taskflow.android.data.local.dao.TaskDao;
import com.taskflow.android.data.local.entity.CategoryEntity;
import com.taskflow.android.data.local.entity.TaskEntity;

@Database(entities = {TaskEntity.class, CategoryEntity.class}, version = 1, exportSchema = false)
@TypeConverters({DateConverter.class})
public abstract class TaskFlowDatabase extends RoomDatabase {

    private static volatile TaskFlowDatabase INSTANCE;

    public abstract TaskDao taskDao();
    public abstract CategoryDao categoryDao();

    public static TaskFlowDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (TaskFlowDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    TaskFlowDatabase.class,
                                    "taskflow_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
