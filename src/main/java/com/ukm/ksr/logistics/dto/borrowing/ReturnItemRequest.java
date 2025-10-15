package com.ukm.ksr.logistics.dto.borrowing;

import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ReturnItemRequest {
    
    @Positive(message = "Return quantity must be positive")
    private Integer returnQuantity;
    
    private String returnNotes;
}