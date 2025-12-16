package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Short link details table
 */
@TableName("b_short_link_details")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShortLinkDetailsPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Primary key ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Link rule code
     */
    private String linkRuleCode;

    /**
     * API code
     */
    private String apiCode;

    /**
     * Short link URL
     */
    private String shortUrl;

    /**
     * Target URL
     */
    private String targetUrl;

    /**
     * Domain
     */
    private String shortDomain;

    /**
     * MD5 unique identifier value
     */
    private String targetKeyMd5;

    /**
     * SHA256 unique identifier value
     */
    private String targetKeySha256;

    /**
     * Unique identifier value
     */
    private String targetKey;

    /**
     * Valid start time
     */
    private String validStartDate;

    /**
     * Valid end time
     */
    private String validEndDate;

    /**
     * Dynamic parameters
     */
    private String linkParams;

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;

    /**
     * Deletion flag (0-normal, 1-deleted)
     */
    private Integer delFlag;

    /**
     * 2025/10/23 21:07
     * Group code in the link transfer rule group
     */
    private String ruleGroupCode;

    /**
     * Webhook enabled:0-off, 1-on, Default 0
     */
    private Byte webhookEnabled;

    /**
     * Link code length
     */
    private Integer linkCodeLength;

    /**
     * 2025/10/23 19:47
     * international dialing code+Phone Number，log encrypt
     * e.g. 8613800000000
     */
    private String phoneNumber;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLinkRuleCode() {
        return linkRuleCode;
    }

    public void setLinkRuleCode(String linkRuleCode) {
        this.linkRuleCode = linkRuleCode;
    }

    public String getApiCode() {
        return apiCode;
    }

    public void setApiCode(String apiCode) {
        this.apiCode = apiCode;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public void setShortUrl(String shortUrl) {
        this.shortUrl = shortUrl;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public String getShortDomain() {
        return shortDomain;
    }

    public void setShortDomain(String shortDomain) {
        this.shortDomain = shortDomain;
    }

    public String getTargetKeyMd5() {
        return targetKeyMd5;
    }

    public void setTargetKeyMd5(String targetKeyMd5) {
        this.targetKeyMd5 = targetKeyMd5;
    }

    public String getTargetKeySha256() {
        return targetKeySha256;
    }

    public void setTargetKeySha256(String targetKeySha256) {
        this.targetKeySha256 = targetKeySha256;
    }

    public String getTargetKey() {
        return targetKey;
    }

    public void setTargetKey(String targetKey) {
        this.targetKey = targetKey;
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

    public String getLinkParams() {
        return linkParams;
    }

    public void setLinkParams(String linkParams) {
        this.linkParams = linkParams;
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

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }

    public String getRuleGroupCode() {
        return ruleGroupCode;
    }

    public void setRuleGroupCode(String ruleGroupCode) {
        this.ruleGroupCode = ruleGroupCode;
    }

    public Byte getWebhookEnabled() {
        return webhookEnabled;
    }

    public void setWebhookEnabled(Byte webhookEnabled) {
        this.webhookEnabled = webhookEnabled;
    }

    public Integer getLinkCodeLength() {
        return linkCodeLength;
    }

    public void setLinkCodeLength(Integer linkCodeLength) {
        this.linkCodeLength = linkCodeLength;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "ShortLinkDetailsPO{" +
                "id=" + id +
                ", linkRuleCode='" + linkRuleCode + '\'' +
                ", apiCode='" + apiCode + '\'' +
                ", shortUrl='" + shortUrl + '\'' +
                ", targetUrl='" + targetUrl + '\'' +
                ", shortDomain='" + shortDomain + '\'' +
                ", targetKeyMd5='" + targetKeyMd5 + '\'' +
                ", targetKeySha256='" + targetKeySha256 + '\'' +
                ", targetKey='" + targetKey + '\'' +
                ", validStartDate='" + validStartDate + '\'' +
                ", validEndDate='" + validEndDate + '\'' +
                ", linkParams='" + linkParams + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", delFlag=" + delFlag +
                ", ruleGroupCode='" + ruleGroupCode + '\'' +
                ", webhookEnabled=" + webhookEnabled +
                ", linkCodeLength=" + linkCodeLength +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
