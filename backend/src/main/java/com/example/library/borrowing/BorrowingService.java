package com.example.library.borrowing;

import com.example.library.borrowing.dto.BorrowingRecordResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BorrowingService {

    private final BorrowingRepository borrowingRepository;

    public BorrowingService(BorrowingRepository borrowingRepository) {
        this.borrowingRepository = borrowingRepository;
    }

    public BorrowingRecordResponse borrow(Long userId, Long inventoryId) {
        return borrowingRepository.borrow(userId, inventoryId);
    }

    public BorrowingRecordResponse returnBook(Long userId, Long recordId) {
        return borrowingRepository.returnBook(userId, recordId);
    }

    public List<BorrowingRecordResponse> findMyBorrowings(Long userId) {
        return borrowingRepository.findByUserId(userId);
    }
}
