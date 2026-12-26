package com.taskflow.android.data.local.entity;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class TaskEntityTest {

    @Test
    public void defaultValues_areCorrect() {
        TaskEntity task = new TaskEntity();
        assertEquals("PENDING", task.getStatus());
        assertEquals("MEDIUM", task.getPriority());
        assertEquals("PENDING_CREATE", task.getSyncStatus());
        assertFalse(task.isDeleted());
    }

    @Test
    public void settersAndGetters_workCorrectly() {
        TaskEntity task = new TaskEntity();
        task.setId(1);
        task.setServerId(100L);
        task.setTitle("Test");
        task.setDescription("Description");
        task.setCategoryId(5L);
        task.setPriority("HIGH");
        task.setStatus("COMPLETED");
        task.setDueDate("2026-12-01");
        task.setDueTime("14:30");
        task.setRecurrenceType("DAILY");
        task.setRecurrenceValue("1");
        task.setDeleted(true);
        task.setSyncStatus("SYNCED");

        Date now = new Date();
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        task.setCompletedAt(now);
        task.setLastModifiedLocally(now);

        assertEquals(1, task.getId());
        assertEquals(Long.valueOf(100L), task.getServerId());
        assertEquals("Test", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(Long.valueOf(5L), task.getCategoryId());
        assertEquals("HIGH", task.getPriority());
        assertEquals("COMPLETED", task.getStatus());
        assertEquals("2026-12-01", task.getDueDate());
        assertEquals("14:30", task.getDueTime());
        assertEquals("DAILY", task.getRecurrenceType());
        assertEquals("1", task.getRecurrenceValue());
        assertTrue(task.isDeleted());
        assertEquals("SYNCED", task.getSyncStatus());
        assertEquals(now, task.getCreatedAt());
        assertEquals(now, task.getUpdatedAt());
        assertEquals(now, task.getCompletedAt());
        assertEquals(now, task.getLastModifiedLocally());
    }
}
