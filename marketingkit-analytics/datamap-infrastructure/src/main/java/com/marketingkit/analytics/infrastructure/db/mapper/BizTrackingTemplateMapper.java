package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplate;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * Link Template Mapper
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Mapper
@DS(DataSourceConstants.DS_MASTER)
public interface BizTrackingTemplateMapper extends BaseMapper<BizTrackingTemplate> {
    
    /**
     * Query all enabled templates
     * 
     * @return enabled template list
     */
    List<BizTrackingTemplate> selectEnabledTemplates();
}
