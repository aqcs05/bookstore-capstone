package com.bookworm.service;

import com.bookworm.dto.BookDto;
import com.bookworm.dto.CategoryDto;

import java.util.List;

public interface CategoryService {
    List<CategoryDto.Response> getAllCategories();
    CategoryDto.Response createCategory(CategoryDto.CreateRequest request);
    CategoryDto.Response getCategoryById(Long id);
    CategoryDto.Response updateCategory(Long id, CategoryDto.CreateRequest request);
    void deleteCategory(Long id);
    BookDto.ListResponse getBooksByCategoryId(Long categoryId, int page, int limit);
}
