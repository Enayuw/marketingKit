package com.marketingkit.analytics.infrastructure.db.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.analytics.infrastructure.config.DataSourceConstants;
import com.marketingkit.analytics.infrastructure.db.po.MkNodeStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Node Statistics Mapper
 * 
 * DataSource: marketingDoris (Doris database)
 * 
 * @author Austin
 * @since 2025/10/16
 */
@Mapper
@DS(DataSourceConstants.DS_MARKETING_DATAMAP)
public interface MkNodeStatisticsMapper extends BaseMapper<MkNodeStatistics> {
    
    /**
     * Batch insert statistics from mk_indicator table
     * 
     * @param statDate Statistics date
     * @param apiCode API code
     * @param linkId Link ID
     * @param linkNodeId Link node ID
     * @param nodeCode Node code
     * @param startTime Start time
     * @param endTime End time
     * @return Number of affected rows
     */
    int insertFromIndicator(@Param("statDate") String statDate,
                           @Param("apiCode") String apiCode,
                           @Param("linkId") Long linkId,
                           @Param("linkNodeId") Long linkNodeId,
                           @Param("nodeCode") String nodeCode,
                           @Param("startTime") String startTime,
                           @Param("endTime") String endTime);
    
    /**
     * Update statistics from mk_indicator table
     * 
     * @param statDate Statistics date
     * @param apiCode API code
     * @param linkId Link ID
     * @param linkNodeId Link node ID
     * @param nodeCode Node code
     * @param startTime Start time
     * @param endTime End time
     * @return Number of affected rows
     */
    int updateFromIndicator(@Param("statDate") String statDate,
                           @Param("apiCode") String apiCode,
                           @Param("linkId") Long linkId,
                           @Param("linkNodeId") Long linkNodeId,
                           @Param("nodeCode") String nodeCode,
                           @Param("startTime") String startTime,
                           @Param("endTime") String endTime);
    
    /**
     * Check if statistics record exists
     * 
     * @param statDate Statistics date
     * @param apiCode API code
     * @param linkId Link ID
     * @param linkNodeId Link node ID
     * @return Returns 1 if exists, 0 if not
     */
    int existsStatistics(@Param("statDate") String statDate,
                         @Param("apiCode") String apiCode,
                         @Param("linkId") Long linkId,
                         @Param("linkNodeId") Long linkNodeId);

}
