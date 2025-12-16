package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Statistics Data Pagination Result
 */
@Data
public class StatisticsPageResultVO {

    @Schema(description = "Statistics summary data")
    private StatisticsSummaryVO summary;

    @Schema(description = "Statistics data list")
    private List<ShortLinkStatisticsResultVO> records;

    @Schema(description = "Total record count")
    private Long total;

    @Schema(description = "Current page number")
    private Long current;

    @Schema(description = "Page size")
    private Long size;
} 