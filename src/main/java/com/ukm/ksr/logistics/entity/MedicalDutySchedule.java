package com.ukm.ksr.logistics.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medical_duty_schedules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicalDutySchedule extends BaseEntity {
    
    @Column(name = "title", nullable = false)
    @NotBlank(message = "Title is required")
    private String title;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "start_time", nullable = false)
    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;
    
    @Column(name = "end_time", nullable = false)
    @NotNull(message = "End time is required")
    private LocalDateTime endTime;
    
    @Column(name = "location", nullable = false)
    @NotBlank(message = "Location is required")
    private String location;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ScheduleStatus status = ScheduleStatus.SCHEDULED;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private SchedulePriority priority = SchedulePriority.NORMAL;
    
    @Column(name = "required_members")
    private Integer requiredMembers = 1;
    
    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MedicalDutyAssignment> assignments = new ArrayList<>();
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    public boolean isFullyAssigned() {
        long activeAssignments = assignments.stream()
                .filter(assignment -> assignment.getStatus() == MedicalDutyAssignment.AssignmentStatus.CONFIRMED)
                .count();
        return activeAssignments >= requiredMembers;
    }
    
    public boolean isOverlapping(LocalDateTime start, LocalDateTime end) {
        return start.isBefore(this.endTime) && end.isAfter(this.startTime);
    }
    
    public enum ScheduleStatus {
        SCHEDULED("Terjadwal"),
        IN_PROGRESS("Sedang Berlangsung"),
        COMPLETED("Selesai"),
        CANCELLED("Dibatalkan");
        
        private final String displayName;
        
        ScheduleStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum SchedulePriority {
        LOW("Rendah"),
        NORMAL("Normal"),
        HIGH("Tinggi"),
        URGENT("Mendesak");
        
        private final String displayName;
        
        SchedulePriority(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}