package com.marketingkit.linkgo.infrastructure.db.po;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UaBlacklistPO {

    /**
     * Primary key ID
     */
    private Long id;

    /**
     * UA pattern
     */
    private String uaPattern;

    /**
     * Match type: 1-prefix match, 2-exact match
     */
    private Integer matchType;

    /**
     * Invalid reason
     */
    private String invalidReason;

    /**
     * Delete flag (0-normal, 1-deleted)
     */
    private Integer delFlag;

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;
}