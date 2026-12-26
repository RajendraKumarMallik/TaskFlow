package com.taskflow.api.dto.task;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskPageResponse {
    private List<TaskResponse> content;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int size;

    public static TaskPageResponse fromPage(Page<TaskResponse> page) {
        return new TaskPageResponse(
            page.getContent(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.getNumber(),
            page.getSize()
        );
    }
}
