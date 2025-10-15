package com.ukm.ksr.logistics.dto.borrowing;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateBorrowingRequest {
    
    @NotNull(message = "Item ID is required")
    private Long itemId;
    
    @Positive(message = "Quantity must be positive")
    private Integer quantity;
    
    private LocalDateTime expectedReturnAt;
    private String notes;
}