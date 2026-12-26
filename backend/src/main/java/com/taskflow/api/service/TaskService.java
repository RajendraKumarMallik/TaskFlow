package com.taskflow.api.service;
import com.taskflow.api.dto.task.TaskPageResponse;
import com.taskflow.api.dto.task.TaskRequest;
import com.taskflow.api.dto.task.TaskResponse;
import com.taskflow.api.entity.Category;
import com.taskflow.api.entity.Tag;
import com.taskflow.api.entity.Task;
import com.taskflow.api.entity.User;
import com.taskflow.api.enums.TaskPriority;
import com.taskflow.api.enums.TaskStatus;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.repository.CategoryRepository;
import com.taskflow.api.repository.TagRepository;
import com.taskflow.api.repository.TaskRepository;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.specification.TaskSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    @Transactional
    public TaskResponse createTask(Long userId, TaskRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findByIdAndUserId(request.getCategoryId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        }

        Set<Tag> tags = getOrCreateTags(userId, request.getTagNames(), user);

        Task task = Task.builder()
                .user(user)
                .category(category)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? TaskPriority.valueOf(request.getPriority()) : TaskPriority.MEDIUM)
                .status(request.getStatus() != null ? TaskStatus.valueOf(request.getStatus()) : TaskStatus.PENDING)
                .dueDate(request.getDueDate())
                .dueTime(request.getDueTime())
                .recurrenceType(request.getRecurrenceType())
                .recurrenceValue(request.getRecurrenceValue())
                .tags(tags)
                .build();

        return mapToDto(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long userId, Long taskId, TaskRequest request) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndUserId(request.getCategoryId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            task.setCategory(category);
        } else {
            task.setCategory(null);
        }

        Set<Tag> tags = getOrCreateTags(userId, request.getTagNames(), task.getUser());

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority() != null ? TaskPriority.valueOf(request.getPriority()) : task.getPriority());
        task.setStatus(request.getStatus() != null ? TaskStatus.valueOf(request.getStatus()) : task.getStatus());
        task.setDueDate(request.getDueDate());
        task.setDueTime(request.getDueTime());
        task.setRecurrenceType(request.getRecurrenceType());
        task.setRecurrenceValue(request.getRecurrenceValue());
        task.setTags(tags);

        return mapToDto(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        task.setDeleted(true);
        taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        return mapToDto(task);
    }

    @Transactional(readOnly = true)
    public TaskPageResponse getTasks(Long userId, TaskStatus status, TaskPriority priority, 
                                     Long categoryId, String search, LocalDate startDate, LocalDate endDate, 
                                     Pageable pageable) {
        Specification<Task> spec = Specification.where(TaskSpecification.withUserId(userId))
                .and(TaskSpecification.withNotDeleted())
                .and(TaskSpecification.withStatus(status))
                .and(TaskSpecification.withPriority(priority))
                .and(TaskSpecification.withCategoryId(categoryId))
                .and(TaskSpecification.withSearch(search))
                .and(TaskSpecification.withDateRange(startDate, endDate));

        Page<Task> page = taskRepository.findAll(spec, pageable);
        Page<TaskResponse> responsePage = page.map(this::mapToDto);
        return TaskPageResponse.fromPage(responsePage);
    }

    @Transactional
    public TaskResponse completeTask(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedAt(LocalDateTime.now());
        return mapToDto(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long userId, Long taskId, TaskStatus status) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        task.setStatus(status);
        if (status == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }
        return mapToDto(taskRepository.save(task));
    }

    private Set<Tag> getOrCreateTags(Long userId, List<String> tagNames, User user) {
        if (tagNames == null || tagNames.isEmpty()) {
            return new HashSet<>();
        }
        
        Set<Tag> existingTags = tagRepository.findByUserIdAndNameIn(userId, new HashSet<>(tagNames));
        Set<String> existingTagNames = existingTags.stream().map(Tag::getName).collect(Collectors.toSet());
        
        Set<Tag> tags = new HashSet<>(existingTags);
        for (String tagName : tagNames) {
            if (!existingTagNames.contains(tagName)) {
                Tag newTag = Tag.builder().user(user).name(tagName).build();
                tags.add(tagRepository.save(newTag));
            }
        }
        return tags;
    }

    private TaskResponse mapToDto(Task task) {
        List<String> tagNames = task.getTags().stream().map(Tag::getName).collect(Collectors.toList());
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .categoryId(task.getCategory() != null ? task.getCategory().getId() : null)
                .categoryName(task.getCategory() != null ? task.getCategory().getName() : null)
                .priority(task.getPriority())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .dueTime(task.getDueTime())
                .recurrenceType(task.getRecurrenceType())
                .recurrenceValue(task.getRecurrenceValue())
                .tagNames(tagNames)
                .isDeleted(task.isDeleted())
                .completedAt(task.getCompletedAt())
                .lastSyncedAt(task.getLastSyncedAt())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
