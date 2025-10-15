package com.ukm.ksr.logistics.dto.medical;

import com.ukm.ksr.logistics.dto.user.UserProfileDto;
import com.ukm.ksr.logistics.entity.MedicalDutyAssignment;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MedicalDutyAssignmentDto {
    
    private Long id;
    private Long scheduleId;
    private UserProfileDto assignedMember;
    private MedicalDutyAssignment.AssignmentStatus status;
    private LocalDateTime assignedAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String notes;
    private UserProfileDto assignedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Computed fields
    private boolean present;
    private boolean completedDuty;
}