package com.ukm.ksr.logistics.repository;

import com.ukm.ksr.logistics.entity.Item;
import com.ukm.ksr.logistics.entity.ItemCategory;
import com.ukm.ksr.logistics.entity.ItemStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    
    Optional<Item> findByItemCode(String itemCode);
    
    boolean existsByItemCode(String itemCode);
    
    @Query("SELECT i FROM Item i WHERE i.deletedAt IS NULL")
    List<Item> findAllActive();
    
    @Query("SELECT i FROM Item i WHERE i.deletedAt IS NULL")
    Page<Item> findAllActive(Pageable pageable);
    
    @Query("SELECT i FROM Item i WHERE i.category = :category AND i.deletedAt IS NULL")
    List<Item> findByCategory(@Param("category") ItemCategory category);
    
    @Query("SELECT i FROM Item i WHERE i.status = :status AND i.deletedAt IS NULL")
    List<Item> findByStatus(@Param("status") ItemStatus status);
    
    @Query("SELECT i FROM Item i WHERE i.status = 'AVAILABLE' AND i.availableQuantity > 0 AND i.deletedAt IS NULL")
    List<Item> findAvailableItems();
    
    @Query("SELECT i FROM Item i WHERE " +
           "(LOWER(i.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.itemCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "i.deletedAt IS NULL")
    Page<Item> searchItems(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT i FROM Item i WHERE i.category = :category AND " +
           "(LOWER(i.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.itemCode) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "i.deletedAt IS NULL")
    Page<Item> searchItemsByCategory(@Param("keyword") String keyword, 
                                   @Param("category") ItemCategory category, 
                                   Pageable pageable);
    
    @Query("SELECT COUNT(i) FROM Item i WHERE i.category = :category AND i.deletedAt IS NULL")
    long countByCategory(@Param("category") ItemCategory category);
    
    @Query("SELECT COUNT(i) FROM Item i WHERE i.status = :status AND i.deletedAt IS NULL")
    long countByStatus(@Param("status") ItemStatus status);
    
    @Query("SELECT SUM(i.quantity) FROM Item i WHERE i.deletedAt IS NULL")
    Long getTotalItemCount();
    
    @Query("SELECT SUM(i.availableQuantity) FROM Item i WHERE i.deletedAt IS NULL")
    Long getTotalAvailableItemCount();
}