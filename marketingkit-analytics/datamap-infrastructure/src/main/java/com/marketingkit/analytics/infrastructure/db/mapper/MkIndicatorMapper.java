package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.dto.NodeDiscoveryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * mk_indicator Table Mapper
 * Used to query indicator data from Doris
 * 
 * DataSource: marketingDoris (Doris database)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Mapper
@DS(DataSourceConstants.DS_MARKETING_DATAMAP)
public interface MkIndicatorMapper extends BaseMapper<Object> {
    
    /**
     * Discover new nodes
     * Query unique node combinations within specified time range
     * 
     * @param startTime Start time, format: yyyy-MM-dd HH:mm:ss
     * @param endTime End time, format: yyyy-MM-dd HH:mm:ss
     * @return List of nodes
     */
    List<NodeDiscoveryDTO> discoverNodes(@Param("startTime") String startTime,
                                         @Param("endTime") String endTime);

}
