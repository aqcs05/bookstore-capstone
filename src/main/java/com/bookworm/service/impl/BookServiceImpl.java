package com.bookworm.service.impl;

import com.bookworm.dto.BookDto;
import com.bookworm.dto.PaginationMeta;
import com.bookworm.entity.Book;
import com.bookworm.entity.BookFormat;
import com.bookworm.entity.Category;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.CategoryRepository;
import com.bookworm.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public BookDto.ListResponse getBooks(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            int page,
            int limit
    ) {
        Sort sort = resolveSort(sortBy);
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), limit, sort);

        Page<Book> bookPage = bookRepository.searchBooks(
                (search != null && !search.isBlank()) ? search.trim() : null,
                categoryId,
                minPrice,
                maxPrice,
                inStock,
                pageable
        );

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

    @Override
    @Transactional
    public BookDto.Response createBook(BookDto.CreateRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        Book book = Book.builder()
                .title(request.getTitle().trim())
                .author(request.getAuthor().trim())
                .price(request.getPrice())
                .category(category)
                .publisher(request.getPublisher().trim())
                .stock(request.getStock())
                .description(request.getDescription())
                .format(request.getFormat() != null ? request.getFormat() : BookFormat.Paperback)
                .language(request.getLanguage() != null ? request.getLanguage().trim() : "English")
                .coverImageUrl(request.getCoverImageUrl())
                .build();

        Book saved = bookRepository.save(book);
        log.info("Created book with id: {}", saved.getId());
        return mapToBookResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookDto.Response getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return mapToBookResponse(book);
    }

    @Override
    @Transactional
    public BookDto.Response updateBook(Long id, BookDto.CreateRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setPrice(request.getPrice());
        book.setCategory(category);
        book.setPublisher(request.getPublisher().trim());
        book.setStock(request.getStock());
        book.setDescription(request.getDescription());
        if (request.getFormat() != null) {
            book.setFormat(request.getFormat());
        }
        if (request.getLanguage() != null) {
            book.setLanguage(request.getLanguage().trim());
        }
        book.setCoverImageUrl(request.getCoverImageUrl());

        Book updated = bookRepository.save(book);
        log.info("Updated book with id: {}", id);
        return mapToBookResponse(updated);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
        log.info("Deleted book with id: {}", id);
    }

    private Sort resolveSort(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return Sort.by("id").descending();
        }
        return switch (sortBy.toLowerCase()) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "title_asc" -> Sort.by("title").ascending();
            case "newest" -> Sort.by("createdDate").descending();
            default -> Sort.by("id").descending();
        };
    }

    public static BookDto.Response mapToBookResponse(Book book) {
        if (book == null) return null;
        return BookDto.Response.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .price(book.getPrice())
                .category(CategoryServiceImpl.mapToCategoryResponse(book.getCategory()))
                .categoryId(book.getCategory() != null ? book.getCategory().getId() : null)
                .publisher(book.getPublisher())
                .stock(book.getStock())
                .description(book.getDescription())
                .format(book.getFormat())
                .language(book.getLanguage())
                .coverImageUrl(book.getCoverImageUrl())
                .build();
    }
}
