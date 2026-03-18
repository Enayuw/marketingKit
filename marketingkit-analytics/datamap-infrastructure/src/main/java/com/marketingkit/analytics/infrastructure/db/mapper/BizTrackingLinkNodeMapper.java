package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.dto.LinkNodeConfigDTO;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingLinkNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Link Node Association Mapper
 * 
 * DataSource: shardingmarketing (TiDB marketing database)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Mapper
@DS(DataSourceConstants.DS_MASTER)
public interface BizTrackingLinkNodeMapper extends BaseMapper<BizTrackingLinkNode> {
    
    /**
     * Query all enabled link node configurations
     * Contains complete information of link, link node, and node dictionary
     * 
     * @return List of link node configurations
     */
    List<LinkNodeConfigDTO> selectEnabledLinkNodeConfigs();
    
    /**
     * Query nodes by link ID
     * 
     * @param linkId link ID
     * @return node list
     */
    List<BizTrackingLinkNode> selectByLinkId(@Param("linkId") Long linkId);
    
    /**
     * Batch insert nodes
     * 
     * @param list node list
     * @return affected rows
     */
    int batchInsert(@Param("list") List<BizTrackingLinkNode> list);
    
    /**
     * Delete nodes by link ID
     * 
     * @param linkId link ID
     * @return affected rows
     */
    int deleteByLinkId(@Param("linkId") Long linkId);
}
