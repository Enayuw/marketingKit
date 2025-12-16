package com.marketingkit.analytics.infrastructure.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Link Statistics DTO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkStatisticsDTO {
    
    private Long totalCount;
    private Long totalMagnitude;
    private LocalDateTime firstUpdateTime;
    private LocalDateTime lastUpdateTime;
    private Integer updateCount;
}
