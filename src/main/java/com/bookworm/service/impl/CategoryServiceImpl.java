package com.bookworm.service.impl;

import com.bookworm.dto.BookDto;
import com.bookworm.dto.CategoryDto;
import com.bookworm.dto.PaginationMeta;
import com.bookworm.entity.Book;
import com.bookworm.entity.Category;
import com.bookworm.exception.DuplicateResourceException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.CategoryRepository;
import com.bookworm.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto.Response> getAllCategories() {
        return categoryRepository.findAll(Sort.by("name").ascending()).stream()
                .map(CategoryServiceImpl::mapToCategoryResponse)
                .toList();
    }

    @Override
    @Transactional
    public CategoryDto.Response createCategory(CategoryDto.CreateRequest request) {
        String trimmedName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("Category '" + trimmedName + "' already exists");
        }

        Category category = Category.builder()
                .name(trimmedName)
                .description(request.getDescription())
                .build();

        Category saved = categoryRepository.save(category);
        log.info("Created category with id: {}", saved.getId());
        return mapToCategoryResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDto.Response getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return mapToCategoryResponse(category);
    }

    @Override
    @Transactional
    public CategoryDto.Response updateCategory(Long id, CategoryDto.CreateRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        String trimmedName = request.getName().trim();
        if (!category.getName().equalsIgnoreCase(trimmedName) && categoryRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("Category '" + trimmedName + "' already exists");
        }

        category.setName(trimmedName);
        category.setDescription(request.getDescription());

        Category updated = categoryRepository.save(category);
        log.info("Updated category with id: {}", id);
        return mapToCategoryResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
        log.info("Deleted category with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public BookDto.ListResponse getBooksByCategoryId(Long categoryId, int page, int limit) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }

        Pageable pageable = PageRequest.of(Math.max(0, page - 1), limit, Sort.by("id").ascending());
        Page<Book> bookPage = bookRepository.findByCategoryId(categoryId, pageable);

        List<BookDto.Response> bookDtos = bookPage.getContent().stream()
                .map(BookServiceImpl::mapToBookResponse)
                .toList();

        PaginationMeta pagination = PaginationMeta.builder()
                .currentPage(page)
                .totalPages(bookPage.getTotalPages())
                .pageSize(limit)
                .totalItems(bookPage.getTotalElements())
                .build();

        return BookDto.ListResponse.builder()
                .books(bookDtos)
                .pagination(pagination)
                .build();
    }

    public static CategoryDto.Response mapToCategoryResponse(Category category) {
        if (category == null) return null;
        return CategoryDto.Response.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}
