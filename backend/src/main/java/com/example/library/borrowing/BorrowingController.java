package com.example.library.borrowing;

import com.example.library.borrowing.dto.BorrowBookRequest;
import com.example.library.borrowing.dto.BorrowingRecordResponse;
import com.example.library.common.ApiResponse;
import com.example.library.security.CustomUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BorrowingController {

    private final BorrowingService borrowingService;

    public BorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }

    @PostMapping("/api/borrowings")
    public ApiResponse<BorrowingRecordResponse> borrow(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody BorrowBookRequest request
    ) {
        // 借閱身份固定取自 JWT，前端不得指定或覆寫 userId。
        return ApiResponse.ok(borrowingService.borrow(principal.getUserId(), request.inventoryId()));
    }

    @PostMapping("/api/borrowings/{recordId}/return")
    public ApiResponse<BorrowingRecordResponse> returnBook(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long recordId
    ) {
        return ApiResponse.ok(borrowingService.returnBook(principal.getUserId(), recordId));
    }

    @GetMapping("/api/me/borrowings")
    public ApiResponse<List<BorrowingRecordResponse>> myBorrowings(
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return ApiResponse.ok(borrowingService.findMyBorrowings(principal.getUserId()));
    }
}
