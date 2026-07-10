package com.example.library.admin;

import com.example.library.admin.dto.AdminBorrowingResponse;
import com.example.library.admin.dto.BookUpsertRequest;
import com.example.library.admin.dto.InventoryCreateRequest;
import com.example.library.admin.dto.InventoryStatusUpdateRequest;
import com.example.library.book.BookRepository;
import com.example.library.book.dto.BookResponse;
import com.example.library.book.dto.InventoryResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final BookRepository bookRepository;
    private final AdminBorrowingRepository adminBorrowingRepository;

    public AdminService(BookRepository bookRepository, AdminBorrowingRepository adminBorrowingRepository) {
        this.bookRepository = bookRepository;
        this.adminBorrowingRepository = adminBorrowingRepository;
    }

    public BookResponse createBook(BookUpsertRequest request) {
        return bookRepository.createBook(request.isbn(), request.name(), request.author(), request.introduction());
    }

    public BookResponse updateBook(String isbn, BookUpsertRequest request) {
        return bookRepository.updateBook(isbn, request.name(), request.author(), request.introduction());
    }

    public InventoryResponse createInventory(InventoryCreateRequest request) {
        return bookRepository.createInventory(request.isbn(), request.status());
    }

    public InventoryResponse updateInventoryStatus(Long inventoryId, InventoryStatusUpdateRequest request) {
        return bookRepository.updateInventoryStatus(inventoryId, request.status());
    }

    public List<AdminBorrowingResponse> findBorrowings(String phoneNumber, String isbn, Long inventoryId, String status) {
        return adminBorrowingRepository.findBorrowings(phoneNumber, isbn, inventoryId, status);
    }
}
