package com.ukm.ksr.logistics.dto.dashboard;

import com.ukm.ksr.logistics.dto.borrowing.BorrowingRecordDto;
import com.ukm.ksr.logistics.dto.medical.MedicalDutyAssignmentDto;
import lombok.Data;

import java.util.List;

@Data
public class UserDashboardDto {
    
    // User's borrowing statistics
    private Long totalBorrowings;
    private Long activeBorrowings;
    private Long overdueBorrowings;
    private List<BorrowingRecordDto> recentBorrowings;
    
    // User's medical duty statistics
    private Long totalAssignments;
    private Long upcomingAssignments;
    private Long completedAssignments;
    private List<MedicalDutyAssignmentDto> upcomingDuties;
    
    // Quick actions available to user
    private boolean canBorrowItems;
    private boolean canManageInventory;
    private boolean canManageSchedules;
}