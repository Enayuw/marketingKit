package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Transfer rule table
 */
@TableName("b_short_link_transfer_rule")
public class ShortLinkTransferRulePO implements Serializable {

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
     * Transfer rule name
     */
    private String linkRuleName;

    /**
     * Transfer code
     */
    private String linkRuleCode;

    /**
     * Short link domain
     */
    private String shortDomain;

    /**
     * Source URL
     */
    private String sourceUrl;

    /**
     * Validity period (days)
     */
    private Integer validPeriodDay;

    /**
     * Validity start date
     */
    private String validStartDate;

    /**
     * Validity end date
     */
    private String validEndDate;

    /**
     * Unique key
     */
    private String targetKey;

    /**
     * Long URL type: 1: fixed long URL rule, 2: dynamic long URL rule
     */
    private Byte longUrlType;

    /**
     * Parameter rule
     */
    private String paramRule;

    /**
     * Deletion flag: 0 for normal, 1 for deleted
     */
    private Byte isDelete;

    /**
     * Operator ID
     */
    private Long optUserId;

    private String optUserName;

    /**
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

    public String getLinkRuleName() {
        return linkRuleName;
    }

    public void setLinkRuleName(String linkRuleName) {
        this.linkRuleName = linkRuleName;
    }

    public String getLinkRuleCode() {
        return linkRuleCode;
    }

    public void setLinkRuleCode(String linkRuleCode) {
        this.linkRuleCode = linkRuleCode;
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

    public String getValidEndDate() {
        return validEndDate;
    }

    public void setValidEndDate(String validEndDate) {
        this.validEndDate = validEndDate;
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

    public Byte getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Byte isDelete) {
        this.isDelete = isDelete;
    }

    public Long getOptUserId() {
        return optUserId;
    }

    public void setOptUserId(Long optUserId) {
        this.optUserId = optUserId;
    }

    public String getOptUserName() {
        return optUserName;
    }

    public void setOptUserName(String optUserName) {
        this.optUserName = optUserName;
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
        return "ShortLinkTransferRulePO{" +
                "id=" + id +
                ", apiCode='" + apiCode + '\'' +
                ", linkRuleName='" + linkRuleName + '\'' +
                ", linkRuleCode='" + linkRuleCode + '\'' +
                ", shortDomain='" + shortDomain + '\'' +
                ", sourceUrl='" + sourceUrl + '\'' +
                ", validPeriodDay=" + validPeriodDay +
                ", validStartDate='" + validStartDate + '\'' +
                ", validEndDate='" + validEndDate + '\'' +
                ", targetKey='" + targetKey + '\'' +
                ", longUrlType=" + longUrlType +
                ", paramRule='" + paramRule + '\'' +
                ", isDelete=" + isDelete +
                ", optUserId=" + optUserId +
                ", optUserName='" + optUserName + '\'' +
                ", ruleGroupCode='" + ruleGroupCode + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
