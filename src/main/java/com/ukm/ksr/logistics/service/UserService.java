package com.ukm.ksr.logistics.service;

import com.ukm.ksr.logistics.dto.user.ChangePasswordRequest;
import com.ukm.ksr.logistics.dto.user.UpdateProfileRequest;
import com.ukm.ksr.logistics.dto.user.UserProfileDto;
import com.ukm.ksr.logistics.entity.User;
import com.ukm.ksr.logistics.exception.BadRequestException;
import com.ukm.ksr.logistics.exception.ResourceNotFoundException;
import com.ukm.ksr.logistics.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserProfileDto getCurrentUserProfile() {
        User currentUser = getCurrentUser();
        return mapToUserProfileDto(currentUser);
    }
    
    @Transactional
    public UserProfileDto updateProfile(UpdateProfileRequest request) {
        User currentUser = getCurrentUser();
        
        // Check if email is being changed and if it's already taken by another user
        if (request.getEmail() != null && !request.getEmail().equals(currentUser.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email is already in use by another user!");
            }
            currentUser.setEmail(request.getEmail());
        }
        
        if (request.getFullName() != null) {
            currentUser.setFullName(request.getFullName());
        }
        if (request.getPhoneNumber() != null) {
            currentUser.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getStudentId() != null) {
            currentUser.setStudentId(request.getStudentId());
        }
        if (request.getDateOfBirth() != null) {
            currentUser.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getAddress() != null) {
            currentUser.setAddress(request.getAddress());
        }
        if (request.getProfilePictureUrl() != null) {
            currentUser.setProfilePictureUrl(request.getProfilePictureUrl());
        }
        
        User updatedUser = userRepository.save(currentUser);
        log.info("User profile updated: {}", updatedUser.getUsername());
        
        return mapToUserProfileDto(updatedUser);
    }
    
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User currentUser = getCurrentUser();
        
        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
            throw new BadRequestException("Current password is incorrect!");
        }
        
        // Check if new password and confirm password match
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match!");
        }
        
        // Update password
        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
        
        log.info("Password changed for user: {}", currentUser.getUsername());
    }
    
    @Transactional
    public void deleteAccount() {
        User currentUser = getCurrentUser();
        currentUser.markAsDeleted();
        currentUser.setIsActive(false);
        userRepository.save(currentUser);
        
        log.info("User account deleted: {}", currentUser.getUsername());
    }
    
    public Page<UserProfileDto> getAllUsers(Pageable pageable) {
        return userRepository.findAllActive(pageable)
                .map(this::mapToUserProfileDto);
    }
    
    public Page<UserProfileDto> searchUsers(String keyword, Pageable pageable) {
        return userRepository.searchUsers(keyword, pageable)
                .map(this::mapToUserProfileDto);
    }
    
    public UserProfileDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        
        if (user.isDeleted()) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        
        return mapToUserProfileDto(user);
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("User not authenticated");
        }
        
        return (User) authentication.getPrincipal();
    }
    
    private UserProfileDto mapToUserProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setStudentId(user.getStudentId());
        dto.setDateOfBirth(user.getDateOfBirth());
        dto.setAddress(user.getAddress());
        dto.setRole(user.getRole());
        dto.setIsActive(user.getIsActive());
        dto.setProfilePictureUrl(user.getProfilePictureUrl());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}