package com.ukm.ksr.logistics.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyScheduleStatsDto {
    
    private String month; // Format: "YYYY-MM"
    private Long totalSchedules;
    private Long completedSchedules;
    private Long totalAssignments;
    private Long completedAssignments;
}