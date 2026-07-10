package com.example.library.book;

import com.example.library.book.dto.BookResponse;
import com.example.library.book.dto.InventoryResponse;
import com.example.library.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ApiResponse<List<BookResponse>> books(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(bookService.findBooks(keyword));
    }

    @GetMapping("/{isbn}")
    public ApiResponse<BookResponse> book(@PathVariable String isbn) {
        return ApiResponse.ok(bookService.findBookDetail(isbn));
    }

    @GetMapping("/{isbn}/inventories")
    public ApiResponse<List<InventoryResponse>> inventories(@PathVariable String isbn) {
        return ApiResponse.ok(bookService.findInventoriesByIsbn(isbn));
    }
}
