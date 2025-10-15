package com.ukm.ksr.logistics.dto.borrowing;

import lombok.Data;

@Data
public class ApproveBorrowingRequest {
    
    private String notes;
    private boolean approved;
}