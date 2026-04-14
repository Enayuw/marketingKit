package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Short link visit log table
 */
@TableName("b_short_link_visit_log")
@Builder
public class ShortLinkVisitLogPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Primary key ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Request ID
     */
    private String reqId;

    /**
     * API code
     */
    private String apiCode;

    /**
     * Link rule code
     */
    private String linkRuleCode;

    /**
     * Unique identifier value
     */
    private String targetKey;

    /**
     * MD5 unique identifier value
     */
    private String targetKeyMd5;

    /**
     * SHA256 unique identifier value
     */
    private String targetKeySha256;

    /**
     * SMS template name
     */
    private String smsTemplate;

    /**
     * Short link URL
     */
    private String shortUrl;

    /**
     * targetUrl
     */
    private String targetUrl;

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
     * deviceBrand
     */
    private String deviceBrand;

    /**
     * deviceModel
     */
    private String deviceModel;

    /**
     * Is abnormal (0-normal, 1-abnormal)
     */
    private Integer isAbnormal;

    /**
     * Abnormal reason description
     */
    private String abnormalReason;

    /**
     * Visitor IP
     */
    private String ip;

    /**
     * Original Country
     */
    private String originalCountry;

    /**
     * Original Region
     */
    private String originalRegion;

    /**
     * Original City
     */
    private String originalCity;

    /**
     * Country Code
     */
    private String countryCode;

    /**
     * Country
     */
    private String country;

    /**
     * Region
     */
    private String region;

    /**
     * City
     */
    private String city;

    /**
     * DataSource
     */
    private String dataSource;

    /**
     * Visit time
     */
    private LocalDateTime visitTime;

    /**
     * Visit date
     */
    private LocalDate visitDate;

    /**
     * User-Agent
     */
    private String uaAgent;
    /**
     * Referer
     */
    private String referer;

    /**
     * Valid flag (0-normal, 1-invalid)
     */
    @TableField("`status`")
    private Integer status;

    /**
     * Invalid reason
     */
    private String failureCause;

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;

    /**
     * Group code in the link transfer rule group
     */
    private String ruleGroupCode;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReqId() {
        return reqId;
    }

    public void setReqId(String reqId) {
        this.reqId = reqId;
    }

    public String getApiCode() {
        return apiCode;
    }

    public void setApiCode(String apiCode) {
        this.apiCode = apiCode;
    }

    public String getLinkRuleCode() {
        return linkRuleCode;
    }

    public void setLinkRuleCode(String linkRuleCode) {
        this.linkRuleCode = linkRuleCode;
    }

    public String getTargetKey() {
        return targetKey;
    }

    public void setTargetKey(String targetKey) {
        this.targetKey = targetKey;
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

    public String getSmsTemplate() {
        return smsTemplate;
    }

    public void setSmsTemplate(String smsTemplate) {
        this.smsTemplate = smsTemplate;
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

    public String getBrowserName() {
        return browserName;
    }

    public void setBrowserName(String browserName) {
        this.browserName = browserName;
    }

    public String getBrowserVersion() {
        return browserVersion;
    }

    public void setBrowserVersion(String browserVersion) {
        this.browserVersion = browserVersion;
    }

    public String getOsName() {
        return osName;
    }

    public void setOsName(String osName) {
        this.osName = osName;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getDeviceBrand() {
        return deviceBrand;
    }

    public void setDeviceBrand(String deviceBrand) {
        this.deviceBrand = deviceBrand;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public Integer getIsAbnormal() {
        return isAbnormal;
    }

    public void setIsAbnormal(Integer isAbnormal) {
        this.isAbnormal = isAbnormal;
    }

    public String getAbnormalReason() {
        return abnormalReason;
    }

    public void setAbnormalReason(String abnormalReason) {
        this.abnormalReason = abnormalReason;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getOriginalCountry() {
        return originalCountry;
    }

    public void setOriginalCountry(String originalCountry) {
        this.originalCountry = originalCountry;
    }

    public String getOriginalRegion() {
        return originalRegion;
    }

    public void setOriginalRegion(String originalRegion) {
        this.originalRegion = originalRegion;
    }

    public String getOriginalCity() {
        return originalCity;
    }

    public void setOriginalCity(String originalCity) {
        this.originalCity = originalCity;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public LocalDateTime getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(LocalDateTime visitTime) {
        this.visitTime = visitTime;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    public String getUaAgent() {
        return uaAgent;
    }

    public void setUaAgent(String uaAgent) {
        this.uaAgent = uaAgent;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getFailureCause() {
        return failureCause;
    }

    public void setFailureCause(String failureCause) {
        this.failureCause = failureCause;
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

    public String getRuleGroupCode() {
        return ruleGroupCode;
    }

    public void setRuleGroupCode(String ruleGroupCode) {
        this.ruleGroupCode = ruleGroupCode;
    }

    public String getReferer() {
        return referer;
    }

    public void setReferer(String referer) {
        this.referer = referer;
    }

    @Override
    public String toString() {
        return "ShortLinkVisitLogPO{" +
                "id=" + id +
                ", reqId='" + reqId + '\'' +
                ", apiCode='" + apiCode + '\'' +
                ", linkRuleCode='" + linkRuleCode + '\'' +
                ", targetKey='" + targetKey + '\'' +
                ", targetKeyMd5='" + targetKeyMd5 + '\'' +
                ", targetKeySha256='" + targetKeySha256 + '\'' +
                ", smsTemplate='" + smsTemplate + '\'' +
                ", shortUrl='" + shortUrl + '\'' +
                ", targetUrl='" + targetUrl + '\'' +
                ", browserName='" + browserName + '\'' +
                ", browserVersion='" + browserVersion + '\'' +
                ", osName='" + osName + '\'' +
                ", osVersion='" + osVersion + '\'' +
                ", deviceType='" + deviceType + '\'' +
                ", deviceBrand='" + deviceBrand + '\'' +
                ", deviceModel='" + deviceModel + '\'' +
                ", isAbnormal=" + isAbnormal +
                ", abnormalReason='" + abnormalReason + '\'' +
                ", ip='" + ip + '\'' +
                ", originalCountry='" + originalCountry + '\'' +
                ", originalRegion='" + originalRegion + '\'' +
                ", originalCity='" + originalCity + '\'' +
                ", countryCode='" + countryCode + '\'' +
                ", country='" + country + '\'' +
                ", region='" + region + '\'' +
                ", city='" + city + '\'' +
                ", visitTime=" + visitTime +
                ", visitDate=" + visitDate +
                ", uaAgent='" + uaAgent + '\'' +
                ", referer='" + referer + '\'' +
                ", status=" + status +
                ", failureCause='" + failureCause + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", ruleGroupCode='" + ruleGroupCode + '\'' +
                '}';
    }
}
