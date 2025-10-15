package com.ukm.ksr.logistics.dto.user;

import com.ukm.ksr.logistics.entity.Role;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UserProfileDto {
    
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phoneNumber;
    private String studentId;
    private LocalDate dateOfBirth;
    private String address;
    private Role role;
    private Boolean isActive;
    private String profilePictureUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}