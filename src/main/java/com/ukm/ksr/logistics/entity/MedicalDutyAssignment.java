package com.ukm.ksr.logistics.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "medical_duty_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicalDutyAssignment extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    @NotNull(message = "Schedule is required")
    private MedicalDutySchedule schedule;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_member_id", nullable = false)
    @NotNull(message = "Assigned member is required")
    private User assignedMember;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;
    
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt = LocalDateTime.now();
    
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
    
    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;
    
    @Column(name = "check_out_time")
    private LocalDateTime checkOutTime;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;
    
    public boolean isPresent() {
        return checkInTime != null;
    }
    
    public boolean hasCompletedDuty() {
        return checkInTime != null && checkOutTime != null;
    }
    
    public enum AssignmentStatus {
        ASSIGNED("Ditugaskan"),
        CONFIRMED("Dikonfirmasi"),
        DECLINED("Ditolak"),
        PRESENT("Hadir"),
        ABSENT("Tidak Hadir"),
        COMPLETED("Selesai");
        
        private final String displayName;
        
        AssignmentStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}