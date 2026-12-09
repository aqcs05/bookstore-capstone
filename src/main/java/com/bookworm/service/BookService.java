package com.bookworm.service;

import com.bookworm.dto.BookDto;

import java.math.BigDecimal;

public interface BookService {
    BookDto.ListResponse getBooks(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            int page,
            int limit
    );
    BookDto.Response createBook(BookDto.CreateRequest request);
    BookDto.Response getBookById(Long id);
    BookDto.Response updateBook(Long id, BookDto.CreateRequest request);
    void deleteBook(Long id);
}
