package com.bookworm.controller;

import com.bookworm.dto.BookDto;
import com.bookworm.dto.CategoryDto;
import com.bookworm.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Book category taxonomy management and category filtering")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "List all categories", description = "Returns all book categories.")
    public ResponseEntity<List<CategoryDto.Response>> getAllCategories() {
        List<CategoryDto.Response> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @PostMapping
    @Operation(summary = "Create a new category (Admin)")
    public ResponseEntity<CategoryDto.Response> createCategory(@Valid @RequestBody CategoryDto.CreateRequest request) {
        CategoryDto.Response response = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<CategoryDto.Response> getCategoryById(@PathVariable("id") Long id) {
        CategoryDto.Response response = categoryService.getCategoryById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update category by ID (Admin)")
    public ResponseEntity<CategoryDto.Response> updateCategory(
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoryDto.CreateRequest request
    ) {
        CategoryDto.Response response = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category by ID (Admin)")
    public ResponseEntity<Void> deleteCategory(@PathVariable("id") Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/books")
    @Operation(summary = "Get books belonging to a specific category")
    public ResponseEntity<BookDto.ListResponse> getBooksByCategoryId(
            @PathVariable("id") Long id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        BookDto.ListResponse response = categoryService.getBooksByCategoryId(id, page, limit);
        return ResponseEntity.ok(response);
    }
}
