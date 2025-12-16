package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Short link daily visit statistics table
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("b_short_link_daily_stat")
public class ShortLinkDailyStatPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Primary key ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * API code
     */
    private String apiCode;

    /**
     * Link rule code
     */
    private String linkRuleCode;

    /**
     * Statistics date
     */
    private LocalDate statDate;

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

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;

    @Override
    public String toString() {
        return "ShortLinkDailyStatPO{" +
        "id = " + id +
        ", apiCode = " + apiCode +
        ", linkRuleCode = " + linkRuleCode +
        ", statDate = " + statDate +
        ", pv = " + pv +
        ", uv = " + uv +
        ", invalidPv = " + invalidPv +
        ", createTime = " + createTime +
        ", updateTime = " + updateTime +
        "}";
    }
}
