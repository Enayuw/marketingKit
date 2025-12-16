package com.marketingkit.analytics.infrastructure.vo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Page Result
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Page result")
public class PageResult<T> {
    
    @Schema(description = "Total records")
    private Long total;
    
    @Schema(description = "Data list")
    private List<T> list;
}
