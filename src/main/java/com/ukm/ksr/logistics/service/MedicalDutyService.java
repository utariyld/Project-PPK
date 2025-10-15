package com.ukm.ksr.logistics.service;

import com.ukm.ksr.logistics.dto.medical.*;
import com.ukm.ksr.logistics.dto.user.UserProfileDto;
import com.ukm.ksr.logistics.entity.MedicalDutyAssignment;
import com.ukm.ksr.logistics.entity.MedicalDutySchedule;
import com.ukm.ksr.logistics.entity.User;
import com.ukm.ksr.logistics.exception.BadRequestException;
import com.ukm.ksr.logistics.exception.ResourceNotFoundException;
import com.ukm.ksr.logistics.repository.MedicalDutyAssignmentRepository;
import com.ukm.ksr.logistics.repository.MedicalDutyScheduleRepository;
import com.ukm.ksr.logistics.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalDutyService {
    
    private final MedicalDutyScheduleRepository scheduleRepository;
    private final MedicalDutyAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public MedicalDutyScheduleDto createSchedule(CreateScheduleRequest request) {
        User currentUser = getCurrentUser();
        
        // Validate time range
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time");
        }
        
        // Check for overlapping schedules at the same location
        List<MedicalDutySchedule> overlappingSchedules = scheduleRepository.findOverlappingSchedules(
                request.getStartTime(), request.getEndTime(), request.getLocation());
        
        if (!overlappingSchedules.isEmpty()) {
            throw new BadRequestException("There is already a schedule at this location during the specified time");
        }
        
        MedicalDutySchedule schedule = new MedicalDutySchedule();
        schedule.setTitle(request.getTitle());
        schedule.setDescription(request.getDescription());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setLocation(request.getLocation());
        schedule.setPriority(request.getPriority());
        schedule.setRequiredMembers(request.getRequiredMembers());
        schedule.setNotes(request.getNotes());
        schedule.setCreatedBy(currentUser);
        schedule.setStatus(MedicalDutySchedule.ScheduleStatus.SCHEDULED);
        
        MedicalDutySchedule savedSchedule = scheduleRepository.save(schedule);
        log.info("Medical duty schedule created: {} at {}", savedSchedule.getTitle(), savedSchedule.getLocation());
        
        return mapToScheduleDto(savedSchedule);
    }
    
    @Transactional
    public MedicalDutyScheduleDto updateSchedule(Long scheduleId, UpdateScheduleRequest request) {
        MedicalDutySchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with id: " + scheduleId));
        
        if (schedule.isDeleted()) {
            throw new ResourceNotFoundException("Schedule not found with id: " + scheduleId);
        }
        
        // Validate time range if both times are provided
        if (request.getStartTime() != null && request.getEndTime() != null) {
            if (request.getEndTime().isBefore(request.getStartTime())) {
                throw new BadRequestException("End time must be after start time");
            }
        }
        
        if (request.getTitle() != null) {
            schedule.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            schedule.setDescription(request.getDescription());
        }
        if (request.getStartTime() != null) {
            schedule.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            schedule.setEndTime(request.getEndTime());
        }
        if (request.getLocation() != null) {
            schedule.setLocation(request.getLocation());
        }
        if (request.getStatus() != null) {
            schedule.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            schedule.setPriority(request.getPriority());
        }
        if (request.getRequiredMembers() != null) {
            schedule.setRequiredMembers(request.getRequiredMembers());
        }
        if (request.getNotes() != null) {
            schedule.setNotes(request.getNotes());
        }
        
        MedicalDutySchedule updatedSchedule = scheduleRepository.save(schedule);
        log.info("Medical duty schedule updated: {}", updatedSchedule.getTitle());
        
        return mapToScheduleDto(updatedSchedule);
    }
    
    @Transactional
    public void deleteSchedule(Long scheduleId) {
        MedicalDutySchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with id: " + scheduleId));
        
        if (schedule.isDeleted()) {
            throw new ResourceNotFoundException("Schedule not found with id: " + scheduleId);
        }
        
        schedule.markAsDeleted();
        scheduleRepository.save(schedule);
        
        log.info("Medical duty schedule deleted: {}", schedule.getTitle());
    }
    
    @Transactional
    public MedicalDutyAssignmentDto assignMember(Long scheduleId, AssignMemberRequest request) {
        User currentUser = getCurrentUser();
        
        MedicalDutySchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with id: " + scheduleId));
        
        if (schedule.isDeleted()) {
            throw new ResourceNotFoundException("Schedule not found with id: " + scheduleId);
        }
        
        User member = userRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getMemberId()));
        
        if (member.isDeleted()) {
            throw new ResourceNotFoundException("User not found with id: " + request.getMemberId());
        }
        
        // Check if member is already assigned to this schedule
        List<MedicalDutyAssignment> existingAssignments = assignmentRepository.findBySchedule(schedule);
        boolean alreadyAssigned = existingAssignments.stream()
                .anyMatch(assignment -> assignment.getAssignedMember().getId().equals(member.getId()) &&
                         assignment.getStatus() != MedicalDutyAssignment.AssignmentStatus.DECLINED);
        
        if (alreadyAssigned) {
            throw new BadRequestException("Member is already assigned to this schedule");
        }
        
        // Check for conflicting assignments
        List<MedicalDutyAssignment> conflicts = assignmentRepository.findConflictingAssignments(
                member, schedule.getStartTime(), schedule.getEndTime());
        
        if (!conflicts.isEmpty()) {
            throw new BadRequestException("Member has conflicting assignments during this time");
        }
        
        MedicalDutyAssignment assignment = new MedicalDutyAssignment();
        assignment.setSchedule(schedule);
        assignment.setAssignedMember(member);
        assignment.setAssignedBy(currentUser);
        assignment.setNotes(request.getNotes());
        assignment.setStatus(MedicalDutyAssignment.AssignmentStatus.ASSIGNED);
        
        MedicalDutyAssignment savedAssignment = assignmentRepository.save(assignment);
        log.info("Member {} assigned to schedule {}", member.getFullName(), schedule.getTitle());
        
        return mapToAssignmentDto(savedAssignment);
    }
    
    @Transactional
    public MedicalDutyAssignmentDto confirmAssignment(Long assignmentId, ConfirmAssignmentRequest request) {
        User currentUser = getCurrentUser();
        
        MedicalDutyAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));
        
        if (assignment.isDeleted()) {
            throw new ResourceNotFoundException("Assignment not found with id: " + assignmentId);
        }
        
        // Only the assigned member can confirm/decline
        if (!assignment.getAssignedMember().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Only the assigned member can confirm or decline this assignment");
        }
        
        if (assignment.getStatus() != MedicalDutyAssignment.AssignmentStatus.ASSIGNED) {
            throw new BadRequestException("Assignment is not in assigned status");
        }
        
        if (request.isConfirmed()) {
            assignment.setStatus(MedicalDutyAssignment.AssignmentStatus.CONFIRMED);
            assignment.setConfirmedAt(LocalDateTime.now());
            log.info("Assignment confirmed by {}", currentUser.getFullName());
        } else {
            assignment.setStatus(MedicalDutyAssignment.AssignmentStatus.DECLINED);
            log.info("Assignment declined by {}", currentUser.getFullName());
        }
        
        if (request.getNotes() != null) {
            assignment.setNotes(assignment.getNotes() + "\n" + request.getNotes());
        }
        
        MedicalDutyAssignment updatedAssignment = assignmentRepository.save(assignment);
        return mapToAssignmentDto(updatedAssignment);
    }
    
    @Transactional
    public MedicalDutyAssignmentDto checkIn(Long assignmentId) {
        User currentUser = getCurrentUser();
        
        MedicalDutyAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));
        
        if (assignment.isDeleted()) {
            throw new ResourceNotFoundException("Assignment not found with id: " + assignmentId);
        }
        
        // Only the assigned member can check in
        if (!assignment.getAssignedMember().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Only the assigned member can check in");
        }
        
        if (assignment.getStatus() != MedicalDutyAssignment.AssignmentStatus.CONFIRMED) {
            throw new BadRequestException("Assignment must be confirmed to check in");
        }
        
        if (assignment.getCheckInTime() != null) {
            throw new BadRequestException("Already checked in");
        }
        
        assignment.setCheckInTime(LocalDateTime.now());
        assignment.setStatus(MedicalDutyAssignment.AssignmentStatus.PRESENT);
        
        MedicalDutyAssignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Member {} checked in for duty", currentUser.getFullName());
        
        return mapToAssignmentDto(updatedAssignment);
    }
    
    @Transactional
    public MedicalDutyAssignmentDto checkOut(Long assignmentId) {
        User currentUser = getCurrentUser();
        
        MedicalDutyAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));
        
        if (assignment.isDeleted()) {
            throw new ResourceNotFoundException("Assignment not found with id: " + assignmentId);
        }
        
        // Only the assigned member can check out
        if (!assignment.getAssignedMember().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Only the assigned member can check out");
        }
        
        if (assignment.getCheckInTime() == null) {
            throw new BadRequestException("Must check in before checking out");
        }
        
        if (assignment.getCheckOutTime() != null) {
            throw new BadRequestException("Already checked out");
        }
        
        assignment.setCheckOutTime(LocalDateTime.now());
        assignment.setStatus(MedicalDutyAssignment.AssignmentStatus.COMPLETED);
        
        MedicalDutyAssignment updatedAssignment = assignmentRepository.save(assignment);
        log.info("Member {} checked out from duty", currentUser.getFullName());
        
        return mapToAssignmentDto(updatedAssignment);
    }
    
    public Page<MedicalDutyScheduleDto> getAllSchedules(Pageable pageable) {
        return scheduleRepository.findAllActive(pageable)
                .map(this::mapToScheduleDto);
    }
    
    public Page<MedicalDutyScheduleDto> searchSchedules(String keyword, Pageable pageable) {
        return scheduleRepository.searchSchedules(keyword, pageable)
                .map(this::mapToScheduleDto);
    }
    
    public List<MedicalDutyScheduleDto> getSchedulesBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return scheduleRepository.findSchedulesBetweenDates(startDate, endDate)
                .stream()
                .map(this::mapToScheduleDto)
                .collect(Collectors.toList());
    }
    
    public List<MedicalDutyScheduleDto> getUpcomingSchedules() {
        return scheduleRepository.findUpcomingSchedules(LocalDateTime.now())
                .stream()
                .map(this::mapToScheduleDto)
                .collect(Collectors.toList());
    }
    
    public Page<MedicalDutyAssignmentDto> getUserAssignments(Pageable pageable) {
        User currentUser = getCurrentUser();
        return assignmentRepository.findByAssignedMember(currentUser, pageable)
                .map(this::mapToAssignmentDto);
    }
    
    public List<MedicalDutyAssignmentDto> getUpcomingUserAssignments() {
        User currentUser = getCurrentUser();
        return assignmentRepository.findUpcomingAssignmentsByMember(currentUser, LocalDateTime.now())
                .stream()
                .map(this::mapToAssignmentDto)
                .collect(Collectors.toList());
    }
    
    public MedicalDutyScheduleDto getScheduleById(Long id) {
        MedicalDutySchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with id: " + id));
        
        if (schedule.isDeleted()) {
            throw new ResourceNotFoundException("Schedule not found with id: " + id);
        }
        
        return mapToScheduleDto(schedule);
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("User not authenticated");
        }
        
        return (User) authentication.getPrincipal();
    }
    
    private MedicalDutyScheduleDto mapToScheduleDto(MedicalDutySchedule schedule) {
        MedicalDutyScheduleDto dto = new MedicalDutyScheduleDto();
        dto.setId(schedule.getId());
        dto.setTitle(schedule.getTitle());
        dto.setDescription(schedule.getDescription());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());
        dto.setLocation(schedule.getLocation());
        dto.setStatus(schedule.getStatus());
        dto.setPriority(schedule.getPriority());
        dto.setRequiredMembers(schedule.getRequiredMembers());
        dto.setNotes(schedule.getNotes());
        dto.setCreatedAt(schedule.getCreatedAt());
        dto.setUpdatedAt(schedule.getUpdatedAt());
        
        if (schedule.getCreatedBy() != null) {
            dto.setCreatedBy(mapToUserProfileDto(schedule.getCreatedBy()));
        }
        
        // Map assignments
        List<MedicalDutyAssignmentDto> assignments = schedule.getAssignments().stream()
                .filter(assignment -> !assignment.isDeleted())
                .map(this::mapToAssignmentDto)
                .collect(Collectors.toList());
        dto.setAssignments(assignments);
        
        // Set computed fields
        dto.setFullyAssigned(schedule.isFullyAssigned());
        dto.setConfirmedAssignments((int) assignments.stream()
                .filter(assignment -> assignment.getStatus() == MedicalDutyAssignment.AssignmentStatus.CONFIRMED)
                .count());
        
        return dto;
    }
    
    private MedicalDutyAssignmentDto mapToAssignmentDto(MedicalDutyAssignment assignment) {
        MedicalDutyAssignmentDto dto = new MedicalDutyAssignmentDto();
        dto.setId(assignment.getId());
        dto.setScheduleId(assignment.getSchedule().getId());
        dto.setAssignedMember(mapToUserProfileDto(assignment.getAssignedMember()));
        dto.setStatus(assignment.getStatus());
        dto.setAssignedAt(assignment.getAssignedAt());
        dto.setConfirmedAt(assignment.getConfirmedAt());
        dto.setCheckInTime(assignment.getCheckInTime());
        dto.setCheckOutTime(assignment.getCheckOutTime());
        dto.setNotes(assignment.getNotes());
        dto.setCreatedAt(assignment.getCreatedAt());
        dto.setUpdatedAt(assignment.getUpdatedAt());
        
        if (assignment.getAssignedBy() != null) {
            dto.setAssignedBy(mapToUserProfileDto(assignment.getAssignedBy()));
        }
        
        // Set computed fields
        dto.setPresent(assignment.isPresent());
        dto.setCompletedDuty(assignment.hasCompletedDuty());
        
        return dto;
    }
    
    private UserProfileDto mapToUserProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole());
        return dto;
    }
}