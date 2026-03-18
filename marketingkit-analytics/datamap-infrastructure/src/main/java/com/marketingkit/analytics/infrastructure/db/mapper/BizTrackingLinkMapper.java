package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingLink;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Link Configuration Mapper
 * 
 * DataSource: shardingmarketing (TiDB marketing database)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Mapper
@DS(DataSourceConstants.DS_MASTER)
public interface BizTrackingLinkMapper extends BaseMapper<BizTrackingLink> {
    
    /**
     * Query links by apiCode
     * 
     * @param apiCode API code
     * @return link list
     */
    List<BizTrackingLink> selectByApiCode(@Param("apiCode") String apiCode);
    
    /**
     * Check if link already exists by apiCode and templateId
     * 
     * @param apiCode API code
     * @param templateId template ID
     * @return count of existing links
     */
    Integer checkLinkExists(@Param("apiCode") String apiCode, @Param("templateId") Long templateId);
}
