package com.taskflow.api.service;
import com.taskflow.api.dto.category.CategoryRequest;
import com.taskflow.api.dto.category.CategoryResponse;
import com.taskflow.api.entity.Category;
import com.taskflow.api.entity.User;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.repository.CategoryRepository;
import com.taskflow.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryResponse createCategory(Long userId, CategoryRequest request) {
        if (categoryRepository.existsByUserIdAndName(userId, request.getName())) {
            throw new DuplicateResourceException("Category with this name already exists");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = Category.builder()
                .user(user)
                .name(request.getName())
                .color(request.getColor())
                .icon(request.getIcon())
                .build();

        return mapToDto(categoryRepository.save(category));
    }

    public CategoryResponse updateCategory(Long userId, Long categoryId, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getName().equals(request.getName()) && categoryRepository.existsByUserIdAndName(userId, request.getName())) {
            throw new DuplicateResourceException("Category with this name already exists");
        }

        category.setName(request.getName());
        category.setColor(request.getColor());
        category.setIcon(request.getIcon());

        return mapToDto(categoryRepository.save(category));
    }

    public void deleteCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        categoryRepository.delete(category);
    }

    public List<CategoryResponse> getCategories(Long userId) {
        return categoryRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void createDefaultCategories(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Category> defaultCategories = Arrays.asList(
                Category.builder().user(user).name("Personal").color("#FF5733").icon("user").build(),
                Category.builder().user(user).name("Work").color("#3380FF").icon("briefcase").build(),
                Category.builder().user(user).name("Study").color("#FFC300").icon("book").build(),
                Category.builder().user(user).name("Shopping").color("#33FF57").icon("shopping-cart").build(),
                Category.builder().user(user).name("Fitness").color("#FF33A8").icon("activity").build(),
                Category.builder().user(user).name("Finance").color("#33FFEC").icon("dollar-sign").build()
        );
        categoryRepository.saveAll(defaultCategories);
    }

    private CategoryResponse mapToDto(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .color(category.getColor())
                .icon(category.getIcon())
                .createdAt(category.getCreatedAt())
                .build();
    }
}
