
package com.smartbudget.controller;

import com.smartbudget.categories.Category;
import com.smartbudget.categories.CategoryService;
import com.smartbudget.dto.category.CategoryResponse;
import com.smartbudget.dto.category.CreateCategoryRequest;
import com.smartbudget.user.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Create a custom category
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CreateCategoryRequest request,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        Category category = categoryService.createCategory(
                request.name().trim(),
                request.type(),
                currentUser.getId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(category));
    }

    // Get all system categories
    @GetMapping("/system")
    public ResponseEntity<List<CategoryResponse>> getSystemCategories() {

        List<CategoryResponse> categories =
                categoryService.getSystemCategories()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(categories);
    }

    // Get categories belonging to current user
    @GetMapping("/mine")
    public ResponseEntity<List<CategoryResponse>> getUserCategories(
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();

        List<CategoryResponse> categories =
                categoryService.getUserCategories(currentUser.getId())
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(categories);
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType()
        );
    }
}
