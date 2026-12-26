package com.taskflow.android.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TaskPageResponse {
    @SerializedName("content")
    private List<TaskResponse> content;

    @SerializedName("totalElements")
    private long totalElements;

    @SerializedName("totalPages")
    private int totalPages;

    @SerializedName("currentPage")
    private int currentPage;

    @SerializedName("size")
    private int size;

    public TaskPageResponse() {}

    public List<TaskResponse> getContent() { return content; }
    public void setContent(List<TaskResponse> content) { this.content = content; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
}
