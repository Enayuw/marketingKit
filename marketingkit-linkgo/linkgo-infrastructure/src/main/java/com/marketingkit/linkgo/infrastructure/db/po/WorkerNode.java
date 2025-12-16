package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * Worker node entity, used for Snowflake algorithm node management and clock callback handling
 */
@Data
@Accessors(chain = true)
@TableName("worker_node")
public class WorkerNode implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Primary key ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Data center ID
     */
    private Integer dataCenterId;

    /**
     * Worker machine ID
     */
    private Integer workerId;

    /**
     * Instance ID
     */
    private String instanceId;

    /**
     * Is active (1: active, 0: inactive)
     */
    private Boolean isActive;

    /**
     * Online time
     */
    private Date onlineTime;

    /**
     * Offline time
     */
    private Date offlineTime;

    /**
     * Last timestamp when ID was generated
     */
    private Long lastTimestamp;

    /**
     * Creation time
     */
    private Date createTime;

    /**
     * Update time
     */
    private Date updateTime;
} 