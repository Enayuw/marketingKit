package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingLinkEdge;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Link Edge Mapper
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Mapper
@DS(DataSourceConstants.DS_MASTER)
public interface BizTrackingLinkEdgeMapper extends BaseMapper<BizTrackingLinkEdge> {
    
    /**
     * Query edges by link ID
     * 
     * @param linkId link ID
     * @return edge list
     */
    List<BizTrackingLinkEdge> selectByLinkId(@Param("linkId") Long linkId);
    
    /**
     * Batch insert edges
     * 
     * @param list edge list
     * @return affected rows
     */
    int batchInsert(@Param("list") List<BizTrackingLinkEdge> list);
    
    /**
     * Delete edges by link ID
     * 
     * @param linkId link ID
     * @return affected rows
     */
    int deleteByLinkId(@Param("linkId") Long linkId);
}
