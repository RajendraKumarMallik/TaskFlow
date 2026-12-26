package com.taskflow.api.controller;
import com.taskflow.api.dto.task.TaskPageResponse;
import com.taskflow.api.dto.task.TaskRequest;
import com.taskflow.api.dto.task.TaskResponse;
import com.taskflow.api.enums.TaskPriority;
import com.taskflow.api.enums.TaskStatus;
import com.taskflow.api.security.UserDetailsImpl;
import com.taskflow.api.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                   @Valid @RequestBody TaskRequest request) {
        return new ResponseEntity<>(taskService.createTask(userDetails.getUser().getId(), request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<TaskPageResponse> getTasks(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        return ResponseEntity.ok(taskService.getTasks(
                userDetails.getUser().getId(), status, priority, categoryId, search, startDate, endDate, pageable));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse> getTask(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                @PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.getTask(userDetails.getUser().getId(), taskId));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                   @PathVariable Long taskId,
                                                   @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(userDetails.getUser().getId(), taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @PathVariable Long taskId) {
        taskService.deleteTask(userDetails.getUser().getId(), taskId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{taskId}/complete")
    public ResponseEntity<TaskResponse> completeTask(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                     @PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.completeTask(userDetails.getUser().getId(), taskId));
    }

    @PatchMapping("/{taskId}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                         @PathVariable Long taskId,
                                                         @RequestParam TaskStatus status) {
        return ResponseEntity.ok(taskService.updateTaskStatus(userDetails.getUser().getId(), taskId, status));
    }
}
