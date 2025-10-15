package com.ukm.ksr.logistics.service;

import com.ukm.ksr.logistics.dto.borrowing.BorrowingRecordDto;
import com.ukm.ksr.logistics.dto.dashboard.*;
import com.ukm.ksr.logistics.dto.medical.MedicalDutyAssignmentDto;
import com.ukm.ksr.logistics.entity.*;
import com.ukm.ksr.logistics.exception.BadRequestException;
import com.ukm.ksr.logistics.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {
    
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;
    private final MedicalDutyScheduleRepository scheduleRepository;
    private final MedicalDutyAssignmentRepository assignmentRepository;
    private final BorrowingService borrowingService;
    private final MedicalDutyService medicalDutyService;
    
    public DashboardStatsDto getAdminDashboardStats() {
        DashboardStatsDto stats = new DashboardStatsDto();
        
        // User Statistics
        stats.setTotalUsers(userRepository.count());
        stats.setActiveUsers((long) userRepository.findAllActiveUsers().size());
        
        Map<String, Long> usersByRole = new HashMap<>();
        for (Role role : Role.values()) {
            usersByRole.put(role.name(), userRepository.countByRole(role));
        }
        stats.setUsersByRole(usersByRole);
        
        // Inventory Statistics
        stats.setTotalItems(itemRepository.getTotalItemCount());
        stats.setAvailableItems(itemRepository.getTotalAvailableItemCount());
        stats.setBorrowedItems(itemRepository.countByStatus(ItemStatus.BORROWED));
        stats.setDamagedItems(itemRepository.countByStatus(ItemStatus.DAMAGED));
        
        Map<String, Long> itemsByCategory = new HashMap<>();
        for (ItemCategory category : ItemCategory.values()) {
            itemsByCategory.put(category.name(), itemRepository.countByCategory(category));
        }
        stats.setItemsByCategory(itemsByCategory);
        
        Map<String, Long> itemsByStatus = new HashMap<>();
        for (ItemStatus status : ItemStatus.values()) {
            itemsByStatus.put(status.name(), itemRepository.countByStatus(status));
        }
        stats.setItemsByStatus(itemsByStatus);
        
        // Borrowing Statistics
        stats.setTotalBorrowings(borrowingRecordRepository.count());
        stats.setActiveBorrowings(borrowingRecordRepository.countByStatus(BorrowingRecord.BorrowingStatus.ACTIVE));
        stats.setOverdueBorrowings((long) borrowingRecordRepository.findOverdueBorrowings(LocalDateTime.now()).size());
        stats.setPendingApprovals(borrowingRecordRepository.countByStatus(BorrowingRecord.BorrowingStatus.PENDING));
        
        // Medical Duty Statistics
        stats.setTotalSchedules(scheduleRepository.count());
        stats.setUpcomingSchedules((long) scheduleRepository.findUpcomingSchedules(LocalDateTime.now()).size());
        stats.setCompletedSchedules(scheduleRepository.countByStatus(MedicalDutySchedule.ScheduleStatus.COMPLETED));
        stats.setTotalAssignments(assignmentRepository.count());
        stats.setConfirmedAssignments((long) assignmentRepository.findByStatus(MedicalDutyAssignment.AssignmentStatus.CONFIRMED).size());
        
        Map<String, Long> schedulesByLocation = new HashMap<>();
        List<String> locations = scheduleRepository.findAllLocations();
        for (String location : locations) {
            long count = scheduleRepository.findByLocation(location).size();
            schedulesByLocation.put(location, count);
        }
        stats.setSchedulesByLocation(schedulesByLocation);
        
        // Monthly statistics (last 6 months)
        stats.setMonthlyBorrowingStats(getMonthlyBorrowingStats());
        stats.setMonthlyScheduleStats(getMonthlyScheduleStats());
        
        return stats;
    }
    
    public UserDashboardDto getUserDashboard() {
        User currentUser = getCurrentUser();
        UserDashboardDto dashboard = new UserDashboardDto();
        
        // User's borrowing statistics
        dashboard.setTotalBorrowings((long) borrowingRecordRepository.findByBorrower(currentUser).size());
        dashboard.setActiveBorrowings(borrowingRecordRepository.countActiveBorrowingsByUser(currentUser));
        
        List<BorrowingRecord> userOverdue = borrowingRecordRepository.findOverdueBorrowings(LocalDateTime.now())
                .stream()
                .filter(record -> record.getBorrower().getId().equals(currentUser.getId()))
                .collect(Collectors.toList());
        dashboard.setOverdueBorrowings((long) userOverdue.size());
        
        // Recent borrowings (last 5)
        List<BorrowingRecordDto> recentBorrowings = borrowingRecordRepository
                .findByBorrower(currentUser, PageRequest.of(0, 5, Sort.by("createdAt").descending()))
                .getContent()
                .stream()
                .map(this::mapToBorrowingRecordDto)
                .collect(Collectors.toList());
        dashboard.setRecentBorrowings(recentBorrowings);
        
        // User's medical duty statistics
        List<MedicalDutyAssignment> userAssignments = assignmentRepository.findByAssignedMember(currentUser);
        dashboard.setTotalAssignments((long) userAssignments.size());
        
        long upcomingCount = assignmentRepository.findUpcomingAssignmentsByMember(currentUser, LocalDateTime.now()).size();
        dashboard.setUpcomingAssignments(upcomingCount);
        
        long completedCount = userAssignments.stream()
                .filter(assignment -> assignment.getStatus() == MedicalDutyAssignment.AssignmentStatus.COMPLETED)
                .count();
        dashboard.setCompletedAssignments(completedCount);
        
        // Upcoming duties (next 5)
        List<MedicalDutyAssignmentDto> upcomingDuties = assignmentRepository
                .findUpcomingAssignmentsByMember(currentUser, LocalDateTime.now())
                .stream()
                .limit(5)
                .map(this::mapToAssignmentDto)
                .collect(Collectors.toList());
        dashboard.setUpcomingDuties(upcomingDuties);
        
        // Set user capabilities
        dashboard.setCanBorrowItems(true); // All authenticated users can borrow
        dashboard.setCanManageInventory(currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.LOGISTICS_OFFICER);
        dashboard.setCanManageSchedules(currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.LOGISTICS_OFFICER);
        
        return dashboard;
    }
    
    private List<MonthlyBorrowingStatsDto> getMonthlyBorrowingStats() {
        // Implementation for monthly borrowing statistics
        // This would typically involve complex queries to group by month
        // For now, returning empty list - can be implemented with native queries
        return List.of();
    }
    
    private List<MonthlyScheduleStatsDto> getMonthlyScheduleStats() {
        // Implementation for monthly schedule statistics
        // This would typically involve complex queries to group by month
        // For now, returning empty list - can be implemented with native queries
        return List.of();
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("User not authenticated");
        }
        
        return (User) authentication.getPrincipal();
    }
    
    private BorrowingRecordDto mapToBorrowingRecordDto(BorrowingRecord record) {
        // Simplified mapping for dashboard - you might want to use the full mapping from BorrowingService
        BorrowingRecordDto dto = new BorrowingRecordDto();
        dto.setId(record.getId());
        dto.setQuantity(record.getQuantity());
        dto.setBorrowedAt(record.getBorrowedAt());
        dto.setExpectedReturnAt(record.getExpectedReturnAt());
        dto.setStatus(record.getStatus());
        dto.setOverdue(record.isOverdue());
        dto.setFullyReturned(record.isFullyReturned());
        dto.setRemainingQuantity(record.getRemainingQuantity());
        return dto;
    }
    
    private MedicalDutyAssignmentDto mapToAssignmentDto(MedicalDutyAssignment assignment) {
        // Simplified mapping for dashboard
        MedicalDutyAssignmentDto dto = new MedicalDutyAssignmentDto();
        dto.setId(assignment.getId());
        dto.setScheduleId(assignment.getSchedule().getId());
        dto.setStatus(assignment.getStatus());
        dto.setAssignedAt(assignment.getAssignedAt());
        dto.setConfirmedAt(assignment.getConfirmedAt());
        dto.setCheckInTime(assignment.getCheckInTime());
        dto.setCheckOutTime(assignment.getCheckOutTime());
        dto.setPresent(assignment.isPresent());
        dto.setCompletedDuty(assignment.hasCompletedDuty());
        return dto;
    }
}