package com.taskflow.api.controller;
import com.taskflow.api.dto.category.CategoryRequest;
import com.taskflow.api.dto.category.CategoryResponse;
import com.taskflow.api.security.UserDetailsImpl;
import com.taskflow.api.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                           @Valid @RequestBody CategoryRequest request) {
        return new ResponseEntity<>(categoryService.createCategory(userDetails.getUser().getId(), request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getCategories(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(categoryService.getCategories(userDetails.getUser().getId()));
    }

    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> updateCategory(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                           @PathVariable Long categoryId,
                                                           @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(userDetails.getUser().getId(), categoryId, request));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                               @PathVariable Long categoryId) {
        categoryService.deleteCategory(userDetails.getUser().getId(), categoryId);
        return ResponseEntity.noContent().build();
    }
}
