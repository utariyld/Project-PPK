package com.ukm.ksr.logistics.dto.medical;

import com.ukm.ksr.logistics.dto.user.UserProfileDto;
import com.ukm.ksr.logistics.entity.MedicalDutySchedule;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class MedicalDutyScheduleDto {
    
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private MedicalDutySchedule.ScheduleStatus status;
    private MedicalDutySchedule.SchedulePriority priority;
    private Integer requiredMembers;
    private String notes;
    private UserProfileDto createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Assignment information
    private List<MedicalDutyAssignmentDto> assignments;
    private boolean fullyAssigned;
    private Integer confirmedAssignments;
}