package com.ukm.ksr.logistics.repository;

import com.ukm.ksr.logistics.entity.BorrowingRecord;
import com.ukm.ksr.logistics.entity.Item;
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
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {
    
    @Query("SELECT br FROM BorrowingRecord br WHERE br.deletedAt IS NULL")
    Page<BorrowingRecord> findAllActive(Pageable pageable);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE br.borrower = :borrower AND br.deletedAt IS NULL")
    List<BorrowingRecord> findByBorrower(@Param("borrower") User borrower);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE br.borrower = :borrower AND br.deletedAt IS NULL")
    Page<BorrowingRecord> findByBorrower(@Param("borrower") User borrower, Pageable pageable);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE br.item = :item AND br.deletedAt IS NULL")
    List<BorrowingRecord> findByItem(@Param("item") Item item);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE br.status = :status AND br.deletedAt IS NULL")
    List<BorrowingRecord> findByStatus(@Param("status") BorrowingRecord.BorrowingStatus status);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE br.status = 'ACTIVE' AND br.deletedAt IS NULL")
    List<BorrowingRecord> findActiveBorrowings();
    
    @Query("SELECT br FROM BorrowingRecord br WHERE " +
           "br.status = 'ACTIVE' AND " +
           "br.expectedReturnAt < :currentTime AND " +
           "br.deletedAt IS NULL")
    List<BorrowingRecord> findOverdueBorrowings(@Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE " +
           "br.borrower = :borrower AND " +
           "br.status = 'ACTIVE' AND " +
           "br.deletedAt IS NULL")
    List<BorrowingRecord> findActiveBorrowingsByUser(@Param("borrower") User borrower);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE " +
           "br.borrowedAt BETWEEN :startDate AND :endDate AND " +
           "br.deletedAt IS NULL")
    List<BorrowingRecord> findBorrowingsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE " +
           "br.status = :status AND br.deletedAt IS NULL")
    long countByStatus(@Param("status") BorrowingRecord.BorrowingStatus status);
    
    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE " +
           "br.borrower = :borrower AND br.status = 'ACTIVE' AND br.deletedAt IS NULL")
    long countActiveBorrowingsByUser(@Param("borrower") User borrower);
    
    @Query("SELECT br FROM BorrowingRecord br WHERE " +
           "(LOWER(br.item.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(br.borrower.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "br.deletedAt IS NULL")
    Page<BorrowingRecord> searchBorrowingRecords(@Param("keyword") String keyword, Pageable pageable);
}