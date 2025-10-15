package com.ukm.ksr.logistics.dto.medical;

import com.ukm.ksr.logistics.entity.MedicalDutySchedule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateScheduleRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;
    
    @NotNull(message = "End time is required")
    private LocalDateTime endTime;
    
    @NotBlank(message = "Location is required")
    private String location;
    
    private MedicalDutySchedule.SchedulePriority priority = MedicalDutySchedule.SchedulePriority.NORMAL;
    
    @Positive(message = "Required members must be positive")
    private Integer requiredMembers = 1;
    
    private String notes;
}