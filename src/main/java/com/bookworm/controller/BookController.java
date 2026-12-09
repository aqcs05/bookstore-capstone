package com.bookworm.controller;

import com.bookworm.dto.BookDto;
import com.bookworm.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "Books", description = "Book catalog browsing, search, filtering, and CRUD management")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Browse, search, and filter books",
               description = "Retrieves a paginated list of books with optional filters for keyword search, category, price range, and sorting.")
    public ResponseEntity<BookDto.ListResponse> getBooks(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(name = "inStock", required = false) Boolean inStock,
            @RequestParam(name = "sortBy", defaultValue = "relevance") String sortBy,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        BookDto.ListResponse response = bookService.getBooks(
                search, categoryId, minPrice, maxPrice, inStock, sortBy, page, limit
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create a new book entry (Admin)")
    public ResponseEntity<BookDto.Response> createBook(@Valid @RequestBody BookDto.CreateRequest request) {
        BookDto.Response response = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book details by ID")
    public ResponseEntity<BookDto.Response> getBookById(@PathVariable("id") Long id) {
        BookDto.Response response = bookService.getBookById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update book by ID (Admin)")
    public ResponseEntity<BookDto.Response> updateBook(
            @PathVariable("id") Long id,
            @Valid @RequestBody BookDto.CreateRequest request
    ) {
        BookDto.Response response = bookService.updateBook(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete book by ID (Admin)")
    public ResponseEntity<Void> deleteBook(@PathVariable("id") Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
