package com.taskflow.android.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TaskRequest {
    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("categoryId")
    private Long categoryId;

    @SerializedName("priority")
    private String priority;

    @SerializedName("status")
    private String status;

    @SerializedName("dueDate")
    private String dueDate;

    @SerializedName("dueTime")
    private String dueTime;

    @SerializedName("recurrenceType")
    private String recurrenceType;

    @SerializedName("recurrenceValue")
    private String recurrenceValue;

    @SerializedName("tagNames")
    private List<String> tagNames;

    public TaskRequest() {}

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
    public List<String> getTagNames() { return tagNames; }
    public void setTagNames(List<String> tagNames) { this.tagNames = tagNames; }
}
