package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Short link domain configuration table
 */
@TableName("b_short_link_domain_config")
public class ShortLinkDomainConfigPO implements Serializable {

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
     * Domain name
     */
    private String shortDomain;

    /**
     * Domain type: 1 for short link domain, 2 for transfer domain
     */
    private Byte shortDomainType;

    /**
     * Request type
     */
    private String requestType;

    /**
     * Transfer type
     */
    private String transferType;

    /**
     * Deletion flag: 0 for normal, 1 for deleted
     */
    private Byte isDelete;

    /**
     * 2025/10/23 21:07
     * Group code in the link transfer rule group
     */
    private String ruleGroupCode;

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getApiCode() {
        return apiCode;
    }

    public void setApiCode(String apiCode) {
        this.apiCode = apiCode;
    }

    public String getShortDomain() {
        return shortDomain;
    }

    public void setShortDomain(String shortDomain) {
        this.shortDomain = shortDomain;
    }

    public Byte getShortDomainType() {
        return shortDomainType;
    }

    public void setShortDomainType(Byte shortDomainType) {
        this.shortDomainType = shortDomainType;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getTransferType() {
        return transferType;
    }

    public void setTransferType(String transferType) {
        this.transferType = transferType;
    }

    public Byte getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Byte isDelete) {
        this.isDelete = isDelete;
    }

    public String getRuleGroupCode() {
        return ruleGroupCode;
    }

    public void setRuleGroupCode(String ruleGroupCode) {
        this.ruleGroupCode = ruleGroupCode;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "ShortLinkDomainConfigPO{" +
                "id=" + id +
                ", apiCode='" + apiCode + '\'' +
                ", shortDomain='" + shortDomain + '\'' +
                ", shortDomainType=" + shortDomainType +
                ", requestType='" + requestType + '\'' +
                ", transferType='" + transferType + '\'' +
                ", isDelete=" + isDelete +
                ", ruleGroupCode='" + ruleGroupCode + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
