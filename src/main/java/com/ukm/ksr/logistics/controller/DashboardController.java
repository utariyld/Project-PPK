package com.ukm.ksr.logistics.controller;

import com.ukm.ksr.logistics.dto.dashboard.DashboardStatsDto;
import com.ukm.ksr.logistics.dto.dashboard.UserDashboardDto;
import com.ukm.ksr.logistics.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dashboard", description = "Dashboard statistics and overview APIs")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get admin dashboard statistics", description = "Get comprehensive dashboard statistics for administrators")
    public ResponseEntity<DashboardStatsDto> getAdminDashboard() {
        DashboardStatsDto stats = dashboardService.getAdminDashboardStats();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/user")
    @Operation(summary = "Get user dashboard", description = "Get personalized dashboard for the current user")
    public ResponseEntity<UserDashboardDto> getUserDashboard() {
        UserDashboardDto dashboard = dashboardService.getUserDashboard();
        return ResponseEntity.ok(dashboard);
    }
}