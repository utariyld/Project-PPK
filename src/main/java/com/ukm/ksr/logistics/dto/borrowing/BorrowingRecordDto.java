package com.ukm.ksr.logistics.dto.borrowing;

import com.ukm.ksr.logistics.dto.item.ItemDto;
import com.ukm.ksr.logistics.dto.user.UserProfileDto;
import com.ukm.ksr.logistics.entity.BorrowingRecord;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BorrowingRecordDto {
    
    private Long id;
    private UserProfileDto borrower;
    private ItemDto item;
    private Integer quantity;
    private LocalDateTime borrowedAt;
    private LocalDateTime expectedReturnAt;
    private LocalDateTime returnedAt;
    private Integer returnedQuantity;
    private BorrowingRecord.BorrowingStatus status;
    private String notes;
    private String returnNotes;
    private UserProfileDto approvedBy;
    private UserProfileDto returnedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Computed fields
    private boolean overdue;
    private boolean fullyReturned;
    private Integer remainingQuantity;
}