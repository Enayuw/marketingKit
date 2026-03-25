package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplateEdge;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Link Template Edge Mapper
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Mapper
@DS(DataSourceConstants.DS_MASTER)
public interface BizTrackingTemplateEdgeMapper extends BaseMapper<BizTrackingTemplateEdge> {
    
    /**
     * Query edges by template ID
     * 
     * @param templateId template ID
     * @return edge list
     */
    List<BizTrackingTemplateEdge> selectByTemplateId(@Param("templateId") Long templateId);
    
    /**
     * Query solid edges by template ID
     * 
     * @param templateId template ID
     * @return solid edge list
     */
    List<BizTrackingTemplateEdge> selectSolidEdgesByTemplateId(@Param("templateId") Long templateId);
}
