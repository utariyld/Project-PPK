package com.ukm.ksr.logistics.dto.medical;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignMemberRequest {
    
    @NotNull(message = "Member ID is required")
    private Long memberId;
    
    private String notes;
}