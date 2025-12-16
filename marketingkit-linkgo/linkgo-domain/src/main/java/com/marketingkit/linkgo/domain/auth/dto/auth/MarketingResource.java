package com.marketingkit.linkgo.domain.auth.dto.auth;

import java.util.Date;

public class MarketingResource {
    /**
     * Resource ID
     */
    private Integer id;

    /**
     * Resource icon
     */
    private String icon;

    /**
     * Resource name
     */
    private String name;

    /**
     * Authority
     */
    private String authority;

    /**
     * Resource path
     */
    private String url;

    /**
     * Resource type (1: first-level menu, 2: second-level menu, 3: third-level menu, 4: button)
     */
    private Integer type;

    /**
     * Parent resource ID
     */
    private Integer parentId;

    /**
     * Resource order
     */
    private Integer sort;

    /**
     * Whether deleted: 1 not deleted, 0 deleted
     */
    private Integer status;

    /**
     * Resource English name
     */
    private String englishName;

    /**
     * Resource category (1: menu, 2: page, 3: button)
     */
    private Integer category;

    /**
     * Creation time
     */
    private Date createTime;

    /**
     * Update time
     */
    private Date updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon == null ? null : icon.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getAuthority() {
        return authority;
    }

    public void setAuthority(String authority) {
        this.authority = authority == null ? null : authority.trim();
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url == null ? null : url.trim();
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getEnglishName() {
        return englishName;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName == null ? null : englishName.trim();
    }

    public Integer getCategory() {
        return category;
    }

    public void setCategory(Integer category) {
        this.category = category;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}