package com.ukm.ksr.logistics.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "borrowing_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BorrowingRecord extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id", nullable = false)
    @NotNull(message = "Borrower is required")
    private User borrower;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @NotNull(message = "Item is required")
    private Item item;
    
    @Column(name = "quantity", nullable = false)
    @Positive(message = "Quantity must be positive")
    private Integer quantity;
    
    @Column(name = "borrowed_at", nullable = false)
    private LocalDateTime borrowedAt;
    
    @Column(name = "expected_return_at")
    private LocalDateTime expectedReturnAt;
    
    @Column(name = "returned_at")
    private LocalDateTime returnedAt;
    
    @Column(name = "returned_quantity")
    private Integer returnedQuantity = 0;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BorrowingStatus status = BorrowingStatus.ACTIVE;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "return_notes", columnDefinition = "TEXT")
    private String returnNotes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "returned_to")
    private User returnedTo;
    
    public boolean isOverdue() {
        return expectedReturnAt != null && 
               LocalDateTime.now().isAfter(expectedReturnAt) && 
               status == BorrowingStatus.ACTIVE;
    }
    
    public boolean isFullyReturned() {
        return returnedQuantity != null && returnedQuantity.equals(quantity);
    }
    
    public Integer getRemainingQuantity() {
        return quantity - (returnedQuantity != null ? returnedQuantity : 0);
    }
    
    public enum BorrowingStatus {
        PENDING("Menunggu Persetujuan"),
        ACTIVE("Sedang Dipinjam"),
        RETURNED("Sudah Dikembalikan"),
        OVERDUE("Terlambat"),
        CANCELLED("Dibatalkan");
        
        private final String displayName;
        
        BorrowingStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}