package com.ukm.ksr.logistics.controller;

import com.ukm.ksr.logistics.dto.medical.*;
import com.ukm.ksr.logistics.service.MedicalDutyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/medical-duty")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Medical Duty Management", description = "Medical duty scheduling and assignment APIs")
public class MedicalDutyController {
    
    private final MedicalDutyService medicalDutyService;
    
    // Schedule Management
    @PostMapping("/schedules")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Create medical duty schedule", description = "Create a new medical duty schedule (Admin/Logistics Officer only)")
    public ResponseEntity<MedicalDutyScheduleDto> createSchedule(@Valid @RequestBody CreateScheduleRequest request) {
        MedicalDutyScheduleDto schedule = medicalDutyService.createSchedule(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(schedule);
    }
    
    @PutMapping("/schedules/{scheduleId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Update medical duty schedule", description = "Update an existing medical duty schedule (Admin/Logistics Officer only)")
    public ResponseEntity<MedicalDutyScheduleDto> updateSchedule(
            @PathVariable Long scheduleId,
            @Valid @RequestBody UpdateScheduleRequest request) {
        MedicalDutyScheduleDto schedule = medicalDutyService.updateSchedule(scheduleId, request);
        return ResponseEntity.ok(schedule);
    }
    
    @DeleteMapping("/schedules/{scheduleId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Delete medical duty schedule", description = "Delete a medical duty schedule (Admin/Logistics Officer only)")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long scheduleId) {
        medicalDutyService.deleteSchedule(scheduleId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/schedules")
    @Operation(summary = "Get all schedules", description = "Get all medical duty schedules with pagination")
    public ResponseEntity<Page<MedicalDutyScheduleDto>> getAllSchedules(Pageable pageable) {
        Page<MedicalDutyScheduleDto> schedules = medicalDutyService.getAllSchedules(pageable);
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/schedules/search")
    @Operation(summary = "Search schedules", description = "Search medical duty schedules by keyword")
    public ResponseEntity<Page<MedicalDutyScheduleDto>> searchSchedules(
            @RequestParam String keyword,
            Pageable pageable) {
        Page<MedicalDutyScheduleDto> schedules = medicalDutyService.searchSchedules(keyword, pageable);
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/schedules/calendar")
    @Operation(summary = "Get schedules by date range", description = "Get medical duty schedules within a date range for calendar view")
    public ResponseEntity<List<MedicalDutyScheduleDto>> getSchedulesBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<MedicalDutyScheduleDto> schedules = medicalDutyService.getSchedulesBetweenDates(startDate, endDate);
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/schedules/upcoming")
    @Operation(summary = "Get upcoming schedules", description = "Get upcoming medical duty schedules")
    public ResponseEntity<List<MedicalDutyScheduleDto>> getUpcomingSchedules() {
        List<MedicalDutyScheduleDto> schedules = medicalDutyService.getUpcomingSchedules();
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/schedules/{scheduleId}")
    @Operation(summary = "Get schedule by ID", description = "Get medical duty schedule details by ID")
    public ResponseEntity<MedicalDutyScheduleDto> getScheduleById(@PathVariable Long scheduleId) {
        MedicalDutyScheduleDto schedule = medicalDutyService.getScheduleById(scheduleId);
        return ResponseEntity.ok(schedule);
    }
    
    // Assignment Management
    @PostMapping("/schedules/{scheduleId}/assign")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Assign member to schedule", description = "Assign a member to a medical duty schedule (Admin/Logistics Officer only)")
    public ResponseEntity<MedicalDutyAssignmentDto> assignMember(
            @PathVariable Long scheduleId,
            @Valid @RequestBody AssignMemberRequest request) {
        MedicalDutyAssignmentDto assignment = medicalDutyService.assignMember(scheduleId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(assignment);
    }
    
    @PutMapping("/assignments/{assignmentId}/confirm")
    @Operation(summary = "Confirm assignment", description = "Confirm or decline a medical duty assignment")
    public ResponseEntity<MedicalDutyAssignmentDto> confirmAssignment(
            @PathVariable Long assignmentId,
            @Valid @RequestBody ConfirmAssignmentRequest request) {
        MedicalDutyAssignmentDto assignment = medicalDutyService.confirmAssignment(assignmentId, request);
        return ResponseEntity.ok(assignment);
    }
    
    @PutMapping("/assignments/{assignmentId}/checkin")
    @Operation(summary = "Check in for duty", description = "Check in for a medical duty assignment")
    public ResponseEntity<MedicalDutyAssignmentDto> checkIn(@PathVariable Long assignmentId) {
        MedicalDutyAssignmentDto assignment = medicalDutyService.checkIn(assignmentId);
        return ResponseEntity.ok(assignment);
    }
    
    @PutMapping("/assignments/{assignmentId}/checkout")
    @Operation(summary = "Check out from duty", description = "Check out from a medical duty assignment")
    public ResponseEntity<MedicalDutyAssignmentDto> checkOut(@PathVariable Long assignmentId) {
        MedicalDutyAssignmentDto assignment = medicalDutyService.checkOut(assignmentId);
        return ResponseEntity.ok(assignment);
    }
    
    @GetMapping("/assignments/my-assignments")
    @Operation(summary = "Get user assignments", description = "Get medical duty assignments for the current user")
    public ResponseEntity<Page<MedicalDutyAssignmentDto>> getUserAssignments(Pageable pageable) {
        Page<MedicalDutyAssignmentDto> assignments = medicalDutyService.getUserAssignments(pageable);
        return ResponseEntity.ok(assignments);
    }
    
    @GetMapping("/assignments/my-upcoming")
    @Operation(summary = "Get upcoming user assignments", description = "Get upcoming medical duty assignments for the current user")
    public ResponseEntity<List<MedicalDutyAssignmentDto>> getUpcomingUserAssignments() {
        List<MedicalDutyAssignmentDto> assignments = medicalDutyService.getUpcomingUserAssignments();
        return ResponseEntity.ok(assignments);
    }
}