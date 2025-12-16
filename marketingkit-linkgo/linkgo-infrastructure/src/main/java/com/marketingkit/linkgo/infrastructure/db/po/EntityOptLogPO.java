package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Operation log table
 */
@Data
@Accessors(chain = true)
@TableName("b_entity_opt_log")
public class EntityOptLogPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Modified record ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Modified record ID
     */
    private String sourceId;

    /**
     * Modified table name
     */
    private String sourceObj;

    /**
     * Modified entity
     */
    private String sourceEntity;

    /**
     * Modification content format [field name]=[old value]->[new value]
     */
    private String content;

    /**
     * Description
     */
    @TableField("`desc`")
    private String desc;

    /**
     * Operator ID
     */
    private String optUserId;

    /**
     * Operator name
     */
    private String optUserName;

    /**
     * Creation time
     */
    private LocalDateTime createTime;

    /**
     * Operation type: 1-Add; 2-Modify
     */
    private Integer optType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getSourceObj() {
        return sourceObj;
    }

    public void setSourceObj(String sourceObj) {
        this.sourceObj = sourceObj;
    }

    public String getSourceEntity() {
        return sourceEntity;
    }

    public void setSourceEntity(String sourceEntity) {
        this.sourceEntity = sourceEntity;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getOptUserId() {
        return optUserId;
    }

    public void setOptUserId(String optUserId) {
        this.optUserId = optUserId;
    }

    public String getOptUserName() {
        return optUserName;
    }

    public void setOptUserName(String optUserName) {
        this.optUserName = optUserName;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getOptType() {
        return optType;
    }

    public void setOptType(Integer optType) {
        this.optType = optType;
    }

    @Override
    public String toString() {
        return "EntityOptLogPO{" +
        "id = " + id +
        ", sourceId = " + sourceId +
        ", sourceObj = " + sourceObj +
        ", sourceEntity = " + sourceEntity +
        ", content = " + content +
        ", desc = " + desc +
        ", optUserId = " + optUserId +
        ", optUserName = " + optUserName +
        ", createTime = " + createTime +
        ", optType = " + optType +
        "}";
    }
}
