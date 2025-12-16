package com.marketingkit.analytics.infrastructure.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Link List Item DTO
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkListItemDTO {
    
    private Long id;
    private String linkCode;
    private String linkName;
    private String bizScene;
    private String description;
    private Integer status;
    private Integer nodeCount;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
