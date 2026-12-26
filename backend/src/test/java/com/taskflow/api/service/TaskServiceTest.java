package com.taskflow.api.service;

import com.taskflow.api.dto.task.TaskPageResponse;
import com.taskflow.api.dto.task.TaskRequest;
import com.taskflow.api.dto.task.TaskResponse;
import com.taskflow.api.entity.Task;
import com.taskflow.api.entity.User;
import com.taskflow.api.enums.RecurrenceType;
import com.taskflow.api.enums.TaskPriority;
import com.taskflow.api.enums.TaskStatus;
import com.taskflow.api.exception.BadRequestException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.repository.CategoryRepository;
import com.taskflow.api.repository.TagRepository;
import com.taskflow.api.repository.TaskRepository;
import com.taskflow.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserRepository userRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private TagRepository tagRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void testCreateTask() {
        TaskRequest request = new TaskRequest();
        request.setTitle("New Task");

        User user = User.builder().id(1L).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        
        Task savedTask = Task.builder().id(100L).title("New Task").user(user).build();
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        TaskResponse response = taskService.createTask(1L, request);

        assertNotNull(response);
        assertEquals("New Task", response.getTitle());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testGetTask() {
        Task task = Task.builder().id(100L).title("Existing Task").build();
        when(taskRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(task));

        TaskResponse response = taskService.getTask(1L, 100L);

        assertNotNull(response);
        assertEquals("Existing Task", response.getTitle());
    }

    @Test
    void testUpdateTask() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Updated Task");

        Task task = Task.builder().id(100L).title("Old Task").user(User.builder().id(1L).build()).build();
        when(taskRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        TaskResponse response = taskService.updateTask(1L, 100L, request);

        assertEquals("Updated Task", response.getTitle());
    }

    @Test
    void testDeleteTask() {
        Task task = Task.builder().id(100L).isDeleted(false).build();
        when(taskRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L, 100L);

        assertTrue(task.isDeleted());
        verify(taskRepository).save(task);
    }

    @Test
    void testCompleteTask() {
        Task task = Task.builder().id(100L).status(TaskStatus.PENDING).build();
        when(taskRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        TaskResponse response = taskService.completeTask(1L, 100L);

        assertEquals(TaskStatus.COMPLETED, response.getStatus());
        assertNotNull(task.getCompletedAt());
    }

    @Test
    void testGetTasksWithPagination() {
        Task task1 = Task.builder().id(1L).title("Task 1").build();
        Task task2 = Task.builder().id(2L).title("Task 2").build();
        Page<Task> page = new PageImpl<>(List.of(task1, task2), PageRequest.of(0, 10), 2);
        
        when(taskRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        TaskPageResponse response = taskService.getTasks(1L, null, null, null, null, null, null, PageRequest.of(0, 10));

        assertEquals(2, response.getContent().size());
        assertEquals(2, response.getTotalElements());
    }

    @Test
    void testCreateTaskDefaultsRecurrenceAndEnums() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Default Task");
        User user = User.builder().id(1L).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        TaskResponse response = taskService.createTask(1L, request);

        assertEquals(TaskPriority.MEDIUM, response.getPriority());
        assertEquals(TaskStatus.PENDING, response.getStatus());
        assertEquals(RecurrenceType.NONE, response.getRecurrenceType());
    }

    @Test
    void testCreateTaskInvalidPriorityThrowsBadRequest() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Bad Priority");
        request.setPriority("SUPER_URGENT");
        User user = User.builder().id(1L).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> taskService.createTask(1L, request));
    }

    @Test
    void testCreateTaskInvalidStatusThrowsBadRequest() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Bad Status");
        request.setStatus("ARCHIVED");
        User user = User.builder().id(1L).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> taskService.createTask(1L, request));
    }

    @Test
    void testCreateTaskLowercasePriorityAccepted() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Lowercase Priority");
        request.setPriority("high");
        User user = User.builder().id(1L).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        TaskResponse response = taskService.createTask(1L, request);

        assertEquals(TaskPriority.HIGH, response.getPriority());
    }

    @Test
    void testGetDeletedTaskThrowsNotFound() {
        Task task = Task.builder().id(101L).title("Deleted").isDeleted(true).build();
        when(taskRepository.findByIdAndUserId(101L, 1L)).thenReturn(Optional.of(task));

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTask(1L, 101L));
    }

    @Test
    void testUpdateTaskPreservesRecurrenceAndUpdatesCompletedAt() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Weekly Task");
        request.setStatus("COMPLETED");

        Task task = Task.builder()
                .id(100L)
                .title("Weekly Task")
                .status(TaskStatus.PENDING)
                .recurrenceType(RecurrenceType.WEEKLY)
                .user(User.builder().id(1L).build())
                .build();
        when(taskRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        TaskResponse completed = taskService.updateTask(1L, 100L, request);
        assertEquals(RecurrenceType.WEEKLY, completed.getRecurrenceType());
        assertNotNull(completed.getCompletedAt());

        request.setStatus("PENDING");
        TaskResponse reopened = taskService.updateTask(1L, 100L, request);
        assertNull(reopened.getCompletedAt());
    }
}
