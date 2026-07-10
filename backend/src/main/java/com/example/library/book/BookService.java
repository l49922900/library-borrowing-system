package com.example.library.book;

import com.example.library.book.dto.BookResponse;
import com.example.library.book.dto.InventoryResponse;
import com.example.library.common.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> findBooks(String keyword) {
        return bookRepository.findBooks(keyword);
    }

    public BookResponse findBookDetail(String isbn) {
        return bookRepository.findBookDetail(isbn)
                .orElseThrow(() -> new BusinessException("BOOK_NOT_FOUND", "Book not found", HttpStatus.NOT_FOUND));
    }

    public List<InventoryResponse> findInventoriesByIsbn(String isbn) {
        findBookDetail(isbn);
        return bookRepository.findInventoriesByIsbn(isbn);
    }
}
