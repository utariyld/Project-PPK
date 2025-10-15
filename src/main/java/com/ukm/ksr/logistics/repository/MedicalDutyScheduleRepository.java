package com.ukm.ksr.logistics.repository;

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
public interface MedicalDutyScheduleRepository extends JpaRepository<MedicalDutySchedule, Long> {
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE mds.deletedAt IS NULL")
    Page<MedicalDutySchedule> findAllActive(Pageable pageable);
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE " +
           "mds.startTime BETWEEN :startDate AND :endDate AND " +
           "mds.deletedAt IS NULL")
    List<MedicalDutySchedule> findSchedulesBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE " +
           "mds.status = :status AND mds.deletedAt IS NULL")
    List<MedicalDutySchedule> findByStatus(@Param("status") MedicalDutySchedule.ScheduleStatus status);
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE " +
           "mds.createdBy = :user AND mds.deletedAt IS NULL")
    List<MedicalDutySchedule> findByCreatedBy(@Param("user") User user);
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE " +
           "mds.location = :location AND mds.deletedAt IS NULL")
    List<MedicalDutySchedule> findByLocation(@Param("location") String location);
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE " +
           "mds.startTime >= :currentTime AND " +
           "mds.status = 'SCHEDULED' AND " +
           "mds.deletedAt IS NULL " +
           "ORDER BY mds.startTime ASC")
    List<MedicalDutySchedule> findUpcomingSchedules(@Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE " +
           "(:startTime < mds.endTime AND :endTime > mds.startTime) AND " +
           "mds.location = :location AND " +
           "mds.status = 'SCHEDULED' AND " +
           "mds.deletedAt IS NULL")
    List<MedicalDutySchedule> findOverlappingSchedules(@Param("startTime") LocalDateTime startTime,
                                                     @Param("endTime") LocalDateTime endTime,
                                                     @Param("location") String location);
    
    @Query("SELECT mds FROM MedicalDutySchedule mds WHERE " +
           "(LOWER(mds.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(mds.location) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "mds.deletedAt IS NULL")
    Page<MedicalDutySchedule> searchSchedules(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT COUNT(mds) FROM MedicalDutySchedule mds WHERE " +
           "mds.status = :status AND mds.deletedAt IS NULL")
    long countByStatus(@Param("status") MedicalDutySchedule.ScheduleStatus status);
    
    @Query("SELECT DISTINCT mds.location FROM MedicalDutySchedule mds WHERE mds.deletedAt IS NULL")
    List<String> findAllLocations();
}