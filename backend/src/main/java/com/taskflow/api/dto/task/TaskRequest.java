package com.taskflow.api.dto.task;
import com.taskflow.api.enums.RecurrenceType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class TaskRequest {
    @NotBlank(message = "Title is required")
    private String title;
    private String description;
    private Long categoryId;
    private String priority;
    private String status;
    private LocalDate dueDate;
    private LocalTime dueTime;
    private RecurrenceType recurrenceType;
    private String recurrenceValue;
    private List<String> tagNames;
}
