package com.example.library.admin;

import com.example.library.admin.dto.AdminBorrowingResponse;
import com.example.library.admin.dto.BookUpsertRequest;
import com.example.library.admin.dto.InventoryCreateRequest;
import com.example.library.admin.dto.InventoryStatusUpdateRequest;
import com.example.library.book.dto.BookResponse;
import com.example.library.book.dto.InventoryResponse;
import com.example.library.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/books")
    public ApiResponse<BookResponse> createBook(@Valid @RequestBody BookUpsertRequest request) {
        return ApiResponse.ok(adminService.createBook(request));
    }

    @PutMapping("/books/{isbn}")
    public ApiResponse<BookResponse> updateBook(
            @PathVariable String isbn,
            @Valid @RequestBody BookUpsertRequest request
    ) {
        return ApiResponse.ok(adminService.updateBook(isbn, request));
    }

    @PostMapping("/inventories")
    public ApiResponse<InventoryResponse> createInventory(@Valid @RequestBody InventoryCreateRequest request) {
        return ApiResponse.ok(adminService.createInventory(request));
    }

    @PutMapping("/inventories/{inventoryId}/status")
    public ApiResponse<InventoryResponse> updateInventoryStatus(
            @PathVariable Long inventoryId,
            @Valid @RequestBody InventoryStatusUpdateRequest request
    ) {
        return ApiResponse.ok(adminService.updateInventoryStatus(inventoryId, request));
    }

    @GetMapping("/borrowings")
    public ApiResponse<List<AdminBorrowingResponse>> borrowings(
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) Long inventoryId,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok(adminService.findBorrowings(phoneNumber, isbn, inventoryId, status));
    }
}
