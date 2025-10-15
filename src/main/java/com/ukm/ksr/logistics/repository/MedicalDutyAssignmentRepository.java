package com.ukm.ksr.logistics.repository;

import com.ukm.ksr.logistics.entity.MedicalDutyAssignment;
import com.ukm.ksr.logistics.entity.MedicalDutySchedule;
import com.ukm.ksr.logistics.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicalDutyAssignmentRepository extends JpaRepository<MedicalDutyAssignment, Long> {
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE mda.deletedAt IS NULL")
    Page<MedicalDutyAssignment> findAllActive(Pageable pageable);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.schedule = :schedule AND mda.deletedAt IS NULL")
    List<MedicalDutyAssignment> findBySchedule(@Param("schedule") MedicalDutySchedule schedule);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.assignedMember = :member AND mda.deletedAt IS NULL")
    List<MedicalDutyAssignment> findByAssignedMember(@Param("member") User member);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.assignedMember = :member AND mda.deletedAt IS NULL")
    Page<MedicalDutyAssignment> findByAssignedMember(@Param("member") User member, Pageable pageable);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.status = :status AND mda.deletedAt IS NULL")
    List<MedicalDutyAssignment> findByStatus(@Param("status") MedicalDutyAssignment.AssignmentStatus status);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.assignedMember = :member AND " +
           "mda.schedule.startTime BETWEEN :startDate AND :endDate AND " +
           "mda.deletedAt IS NULL")
    List<MedicalDutyAssignment> findMemberAssignmentsBetweenDates(@Param("member") User member,
                                                                @Param("startDate") LocalDateTime startDate,
                                                                @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.assignedMember = :member AND " +
           "mda.schedule.startTime >= :currentTime AND " +
           "mda.status IN ('ASSIGNED', 'CONFIRMED') AND " +
           "mda.deletedAt IS NULL " +
           "ORDER BY mda.schedule.startTime ASC")
    List<MedicalDutyAssignment> findUpcomingAssignmentsByMember(@Param("member") User member,
                                                              @Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.assignedMember = :member AND " +
           "(:startTime < mda.schedule.endTime AND :endTime > mda.schedule.startTime) AND " +
           "mda.status IN ('ASSIGNED', 'CONFIRMED') AND " +
           "mda.deletedAt IS NULL")
    List<MedicalDutyAssignment> findConflictingAssignments(@Param("member") User member,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT COUNT(mda) FROM MedicalDutyAssignment mda WHERE " +
           "mda.assignedMember = :member AND " +
           "mda.status = :status AND " +
           "mda.deletedAt IS NULL")
    long countByMemberAndStatus(@Param("member") User member,
                              @Param("status") MedicalDutyAssignment.AssignmentStatus status);
    
    @Query("SELECT COUNT(mda) FROM MedicalDutyAssignment mda WHERE " +
           "mda.schedule = :schedule AND " +
           "mda.status = 'CONFIRMED' AND " +
           "mda.deletedAt IS NULL")
    long countConfirmedAssignmentsBySchedule(@Param("schedule") MedicalDutySchedule schedule);
    
    @Query("SELECT mda FROM MedicalDutyAssignment mda WHERE " +
           "mda.schedule.startTime <= :currentTime AND " +
           "mda.schedule.endTime >= :currentTime AND " +
           "mda.status = 'CONFIRMED' AND " +
           "mda.checkInTime IS NULL AND " +
           "mda.deletedAt IS NULL")
    List<MedicalDutyAssignment> findMissedCheckIns(@Param("currentTime") LocalDateTime currentTime);
}