package com.taskflow.api.dto.task;
import com.taskflow.api.enums.RecurrenceType;
import com.taskflow.api.enums.TaskPriority;
import com.taskflow.api.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private Long categoryId;
    private String categoryName;
    private TaskPriority priority;
    private TaskStatus status;
    private LocalDate dueDate;
    private LocalTime dueTime;
    private RecurrenceType recurrenceType;
    private String recurrenceValue;
    private List<String> tagNames;
    private boolean isDeleted;
    private LocalDateTime completedAt;
    private LocalDateTime lastSyncedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
