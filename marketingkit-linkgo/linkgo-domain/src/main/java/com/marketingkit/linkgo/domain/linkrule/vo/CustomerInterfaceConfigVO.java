package com.marketingkit.linkgo.domain.linkrule.vo;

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
public class CustomerInterfaceConfigVO {

    private Long id;

    private String apiCode;

    private String callbackUrl;

    private Integer isProxy;

    private Integer enableMock;

    private String mockScenario;

    private Integer status;

    private String remark;

    private String ruleGroupCode;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
