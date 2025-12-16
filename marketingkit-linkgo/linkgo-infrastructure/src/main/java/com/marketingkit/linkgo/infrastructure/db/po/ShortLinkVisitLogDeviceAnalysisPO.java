package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Short link visit log device analysis table PO
 * @author allen.lee
 * @date 2025/10/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("b_short_link_visit_log_device_analysis")
public class ShortLinkVisitLogDeviceAnalysisPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Primary key ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Unique identifier value
     */
    private String targetKey;

    /**
     * Short URL
     */
    private String shortUrl;

    /**
     * Target URL
     */
    private String targetUrl;

    /**
     * Visit IP
     */
    private String ip;

    /**
     * User-Agent
     */
    private String uaAgent;

    /**
     * Browser name
     */
    private String browserName;

    /**
     * Browser version
     */
    private String browserVersion;

    /**
     * Operating system name
     */
    private String osName;

    /**
     * Operating system version
     */
    private String osVersion;

    /**
     * Device type
     */
    private String deviceType;

    /**
     * Device brand
     */
    private String deviceBrand;

    /**
     * Is abnormal (0-normal, 1-abnormal)
     */
    private Integer isAbnormal;

    /**
     * Abnormal reason description
     */
    private String abnormalReason;

    /**
     * Visit time
     */
    private LocalDateTime visitTime;

    /**
     * Analysis status (0-unanalyzed, 1-analyzed)
     */
    private Integer analysisStatus;

    /**
     * Create time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;
}

