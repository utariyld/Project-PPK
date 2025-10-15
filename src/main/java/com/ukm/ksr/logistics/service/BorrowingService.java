package com.ukm.ksr.logistics.service;

import com.ukm.ksr.logistics.dto.borrowing.*;
import com.ukm.ksr.logistics.dto.item.ItemDto;
import com.ukm.ksr.logistics.dto.user.UserProfileDto;
import com.ukm.ksr.logistics.entity.BorrowingRecord;
import com.ukm.ksr.logistics.entity.Item;
import com.ukm.ksr.logistics.entity.User;
import com.ukm.ksr.logistics.exception.BadRequestException;
import com.ukm.ksr.logistics.exception.ResourceNotFoundException;
import com.ukm.ksr.logistics.repository.BorrowingRecordRepository;
import com.ukm.ksr.logistics.repository.ItemRepository;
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
public class BorrowingService {
    
    private final BorrowingRecordRepository borrowingRecordRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public BorrowingRecordDto createBorrowingRequest(CreateBorrowingRequest request) {
        User currentUser = getCurrentUser();
        
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + request.getItemId()));
        
        if (item.isDeleted()) {
            throw new ResourceNotFoundException("Item not found with id: " + request.getItemId());
        }
        
        if (!item.isAvailableForBorrowing()) {
            throw new BadRequestException("Item is not available for borrowing");
        }
        
        if (request.getQuantity() > item.getAvailableQuantity()) {
            throw new BadRequestException("Requested quantity exceeds available quantity");
        }
        
        BorrowingRecord borrowingRecord = new BorrowingRecord();
        borrowingRecord.setBorrower(currentUser);
        borrowingRecord.setItem(item);
        borrowingRecord.setQuantity(request.getQuantity());
        borrowingRecord.setBorrowedAt(LocalDateTime.now());
        borrowingRecord.setExpectedReturnAt(request.getExpectedReturnAt());
        borrowingRecord.setNotes(request.getNotes());
        borrowingRecord.setStatus(BorrowingRecord.BorrowingStatus.PENDING);
        
        BorrowingRecord savedRecord = borrowingRecordRepository.save(borrowingRecord);
        log.info("Borrowing request created: {} for item {}", savedRecord.getId(), item.getName());
        
        return mapToBorrowingRecordDto(savedRecord);
    }
    
    @Transactional
    public BorrowingRecordDto approveBorrowingRequest(Long borrowingId, ApproveBorrowingRequest request) {
        User currentUser = getCurrentUser();
        
        BorrowingRecord borrowingRecord = borrowingRecordRepository.findById(borrowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing record not found with id: " + borrowingId));
        
        if (borrowingRecord.isDeleted()) {
            throw new ResourceNotFoundException("Borrowing record not found with id: " + borrowingId);
        }
        
        if (borrowingRecord.getStatus() != BorrowingRecord.BorrowingStatus.PENDING) {
            throw new BadRequestException("Borrowing request is not in pending status");
        }
        
        if (request.isApproved()) {
            Item item = borrowingRecord.getItem();
            
            // Check if item is still available
            if (borrowingRecord.getQuantity() > item.getAvailableQuantity()) {
                throw new BadRequestException("Requested quantity is no longer available");
            }
            
            // Update item availability
            item.borrowItem(borrowingRecord.getQuantity());
            itemRepository.save(item);
            
            borrowingRecord.setStatus(BorrowingRecord.BorrowingStatus.ACTIVE);
            borrowingRecord.setApprovedBy(currentUser);
            
            log.info("Borrowing request approved: {} for item {}", borrowingRecord.getId(), item.getName());
        } else {
            borrowingRecord.setStatus(BorrowingRecord.BorrowingStatus.CANCELLED);
            log.info("Borrowing request cancelled: {}", borrowingRecord.getId());
        }
        
        if (request.getNotes() != null) {
            borrowingRecord.setNotes(borrowingRecord.getNotes() + "\n" + request.getNotes());
        }
        
        BorrowingRecord updatedRecord = borrowingRecordRepository.save(borrowingRecord);
        return mapToBorrowingRecordDto(updatedRecord);
    }
    
    @Transactional
    public BorrowingRecordDto returnItem(Long borrowingId, ReturnItemRequest request) {
        User currentUser = getCurrentUser();
        
        BorrowingRecord borrowingRecord = borrowingRecordRepository.findById(borrowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing record not found with id: " + borrowingId));
        
        if (borrowingRecord.isDeleted()) {
            throw new ResourceNotFoundException("Borrowing record not found with id: " + borrowingId);
        }
        
        if (borrowingRecord.getStatus() != BorrowingRecord.BorrowingStatus.ACTIVE) {
            throw new BadRequestException("Borrowing record is not in active status");
        }
        
        Integer remainingQuantity = borrowingRecord.getRemainingQuantity();
        if (request.getReturnQuantity() > remainingQuantity) {
            throw new BadRequestException("Return quantity exceeds remaining borrowed quantity");
        }
        
        // Update borrowing record
        Integer currentReturnedQuantity = borrowingRecord.getReturnedQuantity() != null ? 
                borrowingRecord.getReturnedQuantity() : 0;
        borrowingRecord.setReturnedQuantity(currentReturnedQuantity + request.getReturnQuantity());
        borrowingRecord.setReturnNotes(request.getReturnNotes());
        borrowingRecord.setReturnedTo(currentUser);
        
        if (borrowingRecord.isFullyReturned()) {
            borrowingRecord.setStatus(BorrowingRecord.BorrowingStatus.RETURNED);
            borrowingRecord.setReturnedAt(LocalDateTime.now());
        }
        
        // Update item availability
        Item item = borrowingRecord.getItem();
        item.returnItem(request.getReturnQuantity());
        itemRepository.save(item);
        
        BorrowingRecord updatedRecord = borrowingRecordRepository.save(borrowingRecord);
        log.info("Item returned: {} quantity {} for borrowing {}", 
                item.getName(), request.getReturnQuantity(), borrowingRecord.getId());
        
        return mapToBorrowingRecordDto(updatedRecord);
    }
    
    public Page<BorrowingRecordDto> getAllBorrowingRecords(Pageable pageable) {
        return borrowingRecordRepository.findAllActive(pageable)
                .map(this::mapToBorrowingRecordDto);
    }
    
    public Page<BorrowingRecordDto> getUserBorrowingRecords(Pageable pageable) {
        User currentUser = getCurrentUser();
        return borrowingRecordRepository.findByBorrower(currentUser, pageable)
                .map(this::mapToBorrowingRecordDto);
    }
    
    public Page<BorrowingRecordDto> searchBorrowingRecords(String keyword, Pageable pageable) {
        return borrowingRecordRepository.searchBorrowingRecords(keyword, pageable)
                .map(this::mapToBorrowingRecordDto);
    }
    
    public List<BorrowingRecordDto> getActiveBorrowings() {
        return borrowingRecordRepository.findActiveBorrowings()
                .stream()
                .map(this::mapToBorrowingRecordDto)
                .collect(Collectors.toList());
    }
    
    public List<BorrowingRecordDto> getOverdueBorrowings() {
        return borrowingRecordRepository.findOverdueBorrowings(LocalDateTime.now())
                .stream()
                .map(this::mapToBorrowingRecordDto)
                .collect(Collectors.toList());
    }
    
    public BorrowingRecordDto getBorrowingRecordById(Long id) {
        BorrowingRecord borrowingRecord = borrowingRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing record not found with id: " + id));
        
        if (borrowingRecord.isDeleted()) {
            throw new ResourceNotFoundException("Borrowing record not found with id: " + id);
        }
        
        return mapToBorrowingRecordDto(borrowingRecord);
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("User not authenticated");
        }
        
        return (User) authentication.getPrincipal();
    }
    
    private BorrowingRecordDto mapToBorrowingRecordDto(BorrowingRecord record) {
        BorrowingRecordDto dto = new BorrowingRecordDto();
        dto.setId(record.getId());
        dto.setBorrower(mapToUserProfileDto(record.getBorrower()));
        dto.setItem(mapToItemDto(record.getItem()));
        dto.setQuantity(record.getQuantity());
        dto.setBorrowedAt(record.getBorrowedAt());
        dto.setExpectedReturnAt(record.getExpectedReturnAt());
        dto.setReturnedAt(record.getReturnedAt());
        dto.setReturnedQuantity(record.getReturnedQuantity());
        dto.setStatus(record.getStatus());
        dto.setNotes(record.getNotes());
        dto.setReturnNotes(record.getReturnNotes());
        
        if (record.getApprovedBy() != null) {
            dto.setApprovedBy(mapToUserProfileDto(record.getApprovedBy()));
        }
        if (record.getReturnedTo() != null) {
            dto.setReturnedTo(mapToUserProfileDto(record.getReturnedTo()));
        }
        
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        
        // Set computed fields
        dto.setOverdue(record.isOverdue());
        dto.setFullyReturned(record.isFullyReturned());
        dto.setRemainingQuantity(record.getRemainingQuantity());
        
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
    
    private ItemDto mapToItemDto(Item item) {
        ItemDto dto = new ItemDto();
        dto.setId(item.getId());
        dto.setItemCode(item.getItemCode());
        dto.setName(item.getName());
        dto.setDescription(item.getDescription());
        dto.setCategory(item.getCategory());
        dto.setStatus(item.getStatus());
        dto.setQuantity(item.getQuantity());
        dto.setAvailableQuantity(item.getAvailableQuantity());
        dto.setLocation(item.getLocation());
        dto.setImageUrl(item.getImageUrl());
        return dto;
    }
}