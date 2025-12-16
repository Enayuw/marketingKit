package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDailyStatPO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * Short link daily visit statistics table Mapper interface
 */
public interface ShortLinkDailyStatMapper extends BaseMapper<ShortLinkDailyStatPO> {

    /**
     * Query statistics record by link rule code and date
     * @param linkRuleCode Link rule code
     * @param statDate Statistics date
     * @return Statistics record
     */
    ShortLinkDailyStatPO findByLinkRuleCodeAndDate(@Param("linkRuleCode") String linkRuleCode, @Param("statDate") LocalDate statDate);

    /**
     * Update statistics data by ID
     */
    void updateStat(@Param("id") Long id, 
                   @Param("pv") Long pv, 
                   @Param("uv") Long uv,
                   @Param("invalidPv") Long invalidPv);

}
