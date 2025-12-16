package com.marketingkit.linkgo.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Detail Data Pagination Result
 */
@Data
public class DetailPageResultVO {

    @Schema(description = "Detail data summary")
    private DetailSummaryVO summary;

    @Schema(description = "Detail data list")
    private List<ShortLinkDetailResultVO> records;

    @Schema(description = "Total record count")
    private Long total;

    @Schema(description = "Current page number")
    private Long current;

    @Schema(description = "Page size")
    private Long size;
} 