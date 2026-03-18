package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplateNode;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Link Template Node Mapper
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Mapper
@DS(DataSourceConstants.DS_MASTER)
public interface BizTrackingTemplateNodeMapper extends BaseMapper<BizTrackingTemplateNode> {
    
    /**
     * Query nodes by template ID
     * 
     * @param templateId template ID
     * @return node list
     */
    List<BizTrackingTemplateNode> selectByTemplateId(@Param("templateId") Long templateId);
}
