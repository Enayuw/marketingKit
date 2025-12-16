package com.marketingkit.analytics.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Node Daily Statistics Table
 * 
 * Table name: mk_node_statistics
 * Database: Doris
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("mk_node_statistics")
public class MkNodeStatistics {
    
    /**
     * Statistics date
     */
    private LocalDate statDate;
    
    /**
     * API code
     */
    private String apiCode;
    
    /**
     * Link ID
     */
    private Long linkId;
    
    /**
     * Link node ID
     */
    private Long linkNodeId;
    
    /**
     * Total call count
     */
    private Long totalCount;
    
    /**
     * Total data magnitude
     */
    private Long totalMagnitude;
    
    /**
     * First statistics time
     */
    private LocalDateTime firstUpdateTime;
    
    /**
     * Last update time
     */
    private LocalDateTime lastUpdateTime;
    
    /**
     * Update count
     */
    private Integer updateCount;
}


