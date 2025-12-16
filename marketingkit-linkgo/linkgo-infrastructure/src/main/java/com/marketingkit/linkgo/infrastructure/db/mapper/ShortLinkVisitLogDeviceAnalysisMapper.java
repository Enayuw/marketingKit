package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkVisitLogDeviceAnalysisPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Short link visit log device analysis table Mapper interface
 * @author allen.lee
 * @date 2025/10/21
 */
@Mapper
public interface ShortLinkVisitLogDeviceAnalysisMapper extends BaseMapper<ShortLinkVisitLogDeviceAnalysisPO> {

    /**
     * Batch query unanalyzed records (records with analysis_status=0)
     * @param limit Query limit
     * @return List of unanalyzed records
     */
    List<ShortLinkVisitLogDeviceAnalysisPO> selectUnanalyzedRecords(@Param("limit") int limit);
}

