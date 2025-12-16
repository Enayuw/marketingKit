package com.marketingkit.linkgo.infrastructure.db.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * One code corresponding to one table
 *
 * @author songjuanjuan
 * @dateTime 2021/10/26 17:30
 */
@Getter
@AllArgsConstructor
public enum TableCodeEnum {


    SHORTLINK_TRASNFER_RULE("01", "b_short_link_transfer_rule","ShortLinkTransferRulePO");


    /**
     * Table corresponding code value
     */
    private final String tableCode;

    /**
     * Table name
     */
    private final String tableName;

    /**
     * Table corresponding entity
     */
    private final String tableEntity;

}
