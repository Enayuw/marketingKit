package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.CustomerInterfaceConfigPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Customer interface configuration mapper
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
@Mapper
public interface CustomerInterfaceConfigMapper extends BaseMapper<CustomerInterfaceConfigPO> {

    /**
     * Get interface configuration by API code
     * 
     * @param apiCode API code
     * @return interface configuration, null if not found or disabled
     */
    CustomerInterfaceConfigPO selectByApiCode(@Param("apiCode") String apiCode);
    /**
     * Get interface configuration by API code
     *
     * @param ruleGroupCode rule group code
     * @return interface configuration, null if not found or disabled
     */
    CustomerInterfaceConfigPO selectByApiCodeAndGroupCode(@Param("ruleGroupCode") String ruleGroupCode);
}
