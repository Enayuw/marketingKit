package com.marketingkit.linkgo.infrastructure.db.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Short Link Access Log Statistics Result VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShortLinkVisitLogStatVO {

    /**
     * apiCode
     */
    private String apiCode;

    /**
     * Link rule code
     */
    private String linkRuleCode;

    /**
     * Visit date
     */
    private LocalDate visitDate;

    /**
     * Visit count (PV)
     */
    private Long pv;

    /**
     * Unique visitor count (UV, based on IP)
     */
    private Long uv;

    /**
     * Invalid visit count (PV)
     */
    private Long invalidPv;
} 