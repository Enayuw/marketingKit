package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Customer interface configuration entity
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("customer_interface_config")
public class CustomerInterfaceConfigPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("api_code")
    private String apiCode;

    @TableField("callback_url")
    private String callbackUrl;

    @TableField("is_proxy")
    private Integer isProxy;

    @TableField("enable_mock")
    private Integer enableMock;

    @TableField("mock_scenario")
    private String mockScenario;

    @TableField("status")
    private Integer status;

    @TableField("remark")
    private String remark;

    @TableField("rule_group_code")
    private String ruleGroupCode;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
