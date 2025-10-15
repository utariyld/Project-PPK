package com.ukm.ksr.logistics.controller;

import com.ukm.ksr.logistics.dto.borrowing.*;
import com.ukm.ksr.logistics.service.BorrowingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowing")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Borrowing Management", description = "Item borrowing and return management APIs")
public class BorrowingController {
    
    private final BorrowingService borrowingService;
    
    @PostMapping("/request")
    @Operation(summary = "Create borrowing request", description = "Create a new borrowing request for an item")
    public ResponseEntity<BorrowingRecordDto> createBorrowingRequest(@Valid @RequestBody CreateBorrowingRequest request) {
        BorrowingRecordDto borrowingRecord = borrowingService.createBorrowingRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(borrowingRecord);
    }
    
    @PutMapping("/approve/{borrowingId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Approve borrowing request", description = "Approve or reject a borrowing request (Admin/Logistics Officer only)")
    public ResponseEntity<BorrowingRecordDto> approveBorrowingRequest(
            @PathVariable Long borrowingId,
            @Valid @RequestBody ApproveBorrowingRequest request) {
        BorrowingRecordDto borrowingRecord = borrowingService.approveBorrowingRequest(borrowingId, request);
        return ResponseEntity.ok(borrowingRecord);
    }
    
    @PutMapping("/return/{borrowingId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Return item", description = "Process item return (Admin/Logistics Officer only)")
    public ResponseEntity<BorrowingRecordDto> returnItem(
            @PathVariable Long borrowingId,
            @Valid @RequestBody ReturnItemRequest request) {
        BorrowingRecordDto borrowingRecord = borrowingService.returnItem(borrowingId, request);
        return ResponseEntity.ok(borrowingRecord);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Get all borrowing records", description = "Get all borrowing records with pagination (Admin/Logistics Officer only)")
    public ResponseEntity<Page<BorrowingRecordDto>> getAllBorrowingRecords(Pageable pageable) {
        Page<BorrowingRecordDto> borrowingRecords = borrowingService.getAllBorrowingRecords(pageable);
        return ResponseEntity.ok(borrowingRecords);
    }
    
    @GetMapping("/my-borrowings")
    @Operation(summary = "Get user borrowing records", description = "Get borrowing records for the current user")
    public ResponseEntity<Page<BorrowingRecordDto>> getUserBorrowingRecords(Pageable pageable) {
        Page<BorrowingRecordDto> borrowingRecords = borrowingService.getUserBorrowingRecords(pageable);
        return ResponseEntity.ok(borrowingRecords);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Search borrowing records", description = "Search borrowing records by keyword (Admin/Logistics Officer only)")
    public ResponseEntity<Page<BorrowingRecordDto>> searchBorrowingRecords(
            @RequestParam String keyword,
            Pageable pageable) {
        Page<BorrowingRecordDto> borrowingRecords = borrowingService.searchBorrowingRecords(keyword, pageable);
        return ResponseEntity.ok(borrowingRecords);
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Get active borrowings", description = "Get all active borrowing records (Admin/Logistics Officer only)")
    public ResponseEntity<List<BorrowingRecordDto>> getActiveBorrowings() {
        List<BorrowingRecordDto> activeBorrowings = borrowingService.getActiveBorrowings();
        return ResponseEntity.ok(activeBorrowings);
    }
    
    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LOGISTICS_OFFICER')")
    @Operation(summary = "Get overdue borrowings", description = "Get all overdue borrowing records (Admin/Logistics Officer only)")
    public ResponseEntity<List<BorrowingRecordDto>> getOverdueBorrowings() {
        List<BorrowingRecordDto> overdueBorrowings = borrowingService.getOverdueBorrowings();
        return ResponseEntity.ok(overdueBorrowings);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get borrowing record by ID", description = "Get borrowing record details by ID")
    public ResponseEntity<BorrowingRecordDto> getBorrowingRecordById(@PathVariable Long id) {
        BorrowingRecordDto borrowingRecord = borrowingService.getBorrowingRecordById(id);
        return ResponseEntity.ok(borrowingRecord);
    }
}