package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * Short link transfer rule group
 * </p>
 *
 * @author DEFAULT
 * @since 2025-10-23
 */
@TableName("short_link_transfer_rule_group")
public class ShortLinkTransferRuleGroupPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Primary key ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Group name
     */
    private String groupName;

    /**
     * Group ID
     */
    private String groupCode;

    /**
     * Short domain name
     */
    private String shortDomain;

    /**
     * Target URL to redirect to
     */
    private String sourceUrl;

    /**
     * Validity period in days
     */
    private Integer validPeriodDay;

    /**
     * Validity start date, format: yyyy-MM-dd
     */
    private String validStartDate;

    /**
     * Unique identifier key
     */
    private String targetKey;

    /**
     * Long URL type: 1: fixed long URL rule, 2: dynamic long URL rule, 3: dynamic long URL rule (no concatenation)
     */
    private Byte longUrlType;

    /**
     * Parameter rule
     */
    private String paramRule;

    /**
     * System type: IN = internal, EX = external
     */
    private String sysType;

    /**
     * Deleted flag: 0 = normal, 1 = deleted
     */
    private Byte isDelete;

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

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public String getShortDomain() {
        return shortDomain;
    }

    public void setShortDomain(String shortDomain) {
        this.shortDomain = shortDomain;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Integer getValidPeriodDay() {
        return validPeriodDay;
    }

    public void setValidPeriodDay(Integer validPeriodDay) {
        this.validPeriodDay = validPeriodDay;
    }

    public String getValidStartDate() {
        return validStartDate;
    }

    public void setValidStartDate(String validStartDate) {
        this.validStartDate = validStartDate;
    }

    public String getTargetKey() {
        return targetKey;
    }

    public void setTargetKey(String targetKey) {
        this.targetKey = targetKey;
    }

    public Byte getLongUrlType() {
        return longUrlType;
    }

    public void setLongUrlType(Byte longUrlType) {
        this.longUrlType = longUrlType;
    }

    public String getParamRule() {
        return paramRule;
    }

    public void setParamRule(String paramRule) {
        this.paramRule = paramRule;
    }

    public String getSysType() {
        return sysType;
    }

    public void setSysType(String sysType) {
        this.sysType = sysType;
    }

    public Byte getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Byte isDelete) {
        this.isDelete = isDelete;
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
        return "ShortLinkTransferRuleGroupPO{" +
                "id=" + id +
                ", groupName='" + groupName + '\'' +
                ", groupCode='" + groupCode + '\'' +
                ", shortDomain='" + shortDomain + '\'' +
                ", sourceUrl='" + sourceUrl + '\'' +
                ", validPeriodDay=" + validPeriodDay +
                ", validStartDate='" + validStartDate + '\'' +
                ", targetKey='" + targetKey + '\'' +
                ", longUrlType=" + longUrlType +
                ", paramRule='" + paramRule + '\'' +
                ", sysType='" + sysType + '\'' +
                ", isDelete=" + isDelete +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
