package com.ukm.ksr.logistics.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyBorrowingStatsDto {
    
    private String month; // Format: "YYYY-MM"
    private Long totalBorrowings;
    private Long completedReturns;
    private Long overdueBorrowings;
}