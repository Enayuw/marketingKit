package com.marketingkit.linkgo.domain.auth.dto.auth;

import lombok.Data;

import java.util.Date;

@Data
public class MarketingRole {
    /**
     * Role ID
     */
    private Integer id;

    /**
     * Role name (English)
     */
    private String name;

    /**
     * Role description
     */
    private String nameRemark;

    /**
     * 0: normal, 1: deleted
     */
    private Integer status;

    /**
     * Creation time
     */
    private Date createTime;

    /**
     * Update time
     */
    private Date updateTime;

    /**
     * Whether this role is selected
     */
    private boolean select = false;

    /**
     * Role permission resources, multiple resources separated by commas
     */
    private String allResource;
}