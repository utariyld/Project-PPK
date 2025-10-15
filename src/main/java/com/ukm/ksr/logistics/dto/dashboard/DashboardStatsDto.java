package com.ukm.ksr.logistics.dto.dashboard;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardStatsDto {
    
    // User Statistics
    private Long totalUsers;
    private Long activeUsers;
    private Map<String, Long> usersByRole;
    
    // Inventory Statistics
    private Long totalItems;
    private Long availableItems;
    private Long borrowedItems;
    private Long damagedItems;
    private Map<String, Long> itemsByCategory;
    private Map<String, Long> itemsByStatus;
    
    // Borrowing Statistics
    private Long totalBorrowings;
    private Long activeBorrowings;
    private Long overdueBorrowings;
    private Long pendingApprovals;
    private List<MonthlyBorrowingStatsDto> monthlyBorrowingStats;
    
    // Medical Duty Statistics
    private Long totalSchedules;
    private Long upcomingSchedules;
    private Long completedSchedules;
    private Long totalAssignments;
    private Long confirmedAssignments;
    private Map<String, Long> schedulesByLocation;
    private List<MonthlyScheduleStatsDto> monthlyScheduleStats;
}