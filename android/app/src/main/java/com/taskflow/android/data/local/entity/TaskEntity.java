package com.taskflow.android.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "tasks")
public class TaskEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private Long serverId;
    private String title;
    private String description;
    private Long categoryId;
    private String priority;
    private String status;
    private String dueDate;
    private String dueTime;
    private String recurrenceType;
    private String recurrenceValue;
    private boolean isDeleted;
    private String syncStatus;
    private Date createdAt;
    private Date updatedAt;
    private Date completedAt;
    private Date lastModifiedLocally;

    public TaskEntity() {
        this.status = "PENDING";
        this.priority = "MEDIUM";
        this.syncStatus = "PENDING_CREATE";
        this.isDeleted = false;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public Long getServerId() { return serverId; }
    public void setServerId(Long serverId) { this.serverId = serverId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getDueTime() { return dueTime; }
    public void setDueTime(String dueTime) { this.dueTime = dueTime; }

    public String getRecurrenceType() { return recurrenceType; }
    public void setRecurrenceType(String recurrenceType) { this.recurrenceType = recurrenceType; }

    public String getRecurrenceValue() { return recurrenceValue; }
    public void setRecurrenceValue(String recurrenceValue) { this.recurrenceValue = recurrenceValue; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public Date getCompletedAt() { return completedAt; }
    public void setCompletedAt(Date completedAt) { this.completedAt = completedAt; }

    public Date getLastModifiedLocally() { return lastModifiedLocally; }
    public void setLastModifiedLocally(Date lastModifiedLocally) { this.lastModifiedLocally = lastModifiedLocally; }
}
