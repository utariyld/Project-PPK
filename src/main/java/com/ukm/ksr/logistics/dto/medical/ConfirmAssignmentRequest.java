package com.ukm.ksr.logistics.dto.medical;

import lombok.Data;

@Data
public class ConfirmAssignmentRequest {
    
    private boolean confirmed;
    private String notes;
}