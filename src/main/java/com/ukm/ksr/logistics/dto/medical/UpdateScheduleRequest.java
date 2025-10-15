package com.ukm.ksr.logistics.dto.medical;

import com.ukm.ksr.logistics.entity.MedicalDutySchedule;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateScheduleRequest {
    
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private MedicalDutySchedule.ScheduleStatus status;
    private MedicalDutySchedule.SchedulePriority priority;
    
    @Positive(message = "Required members must be positive")
    private Integer requiredMembers;
    
    private String notes;
}