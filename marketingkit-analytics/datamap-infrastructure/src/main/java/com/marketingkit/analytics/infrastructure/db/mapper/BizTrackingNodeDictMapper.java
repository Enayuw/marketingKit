package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingNodeDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Business Tracking Node Dictionary Mapper
 * 
 * DataSource: shardingmarketing (TiDB marketing database)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Mapper
@DS(DataSourceConstants.DS_MASTER)
public interface BizTrackingNodeDictMapper extends BaseMapper<BizTrackingNodeDict> {
    
    /**
     * Check if node exists
     * 
     * @param nodeCode Node code
     * @param apiCode API code
     * @param nodeType Node type
     * @return Returns 1 if exists, 0 if not
     */
    Integer checkNodeExists(@Param("nodeCode") String nodeCode,
                           @Param("apiCode") String apiCode,
                           @Param("nodeType") String nodeType);
    
    /**
     * Update node's last seen time
     * 
     * @param nodeCode Node code
     * @param apiCode API code
     * @param nodeType Node type
     * @return Number of updated rows
     */
    Integer updateLastSeenTime(@Param("nodeCode") String nodeCode,
                              @Param("apiCode") String apiCode,
                              @Param("nodeType") String nodeType);

}
