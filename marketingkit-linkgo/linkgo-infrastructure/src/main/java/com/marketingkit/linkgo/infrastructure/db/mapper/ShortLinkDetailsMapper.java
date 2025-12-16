package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDetailsPO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Short link details table Mapper interface
 */
public interface ShortLinkDetailsMapper extends BaseMapper<ShortLinkDetailsPO> {


    /**
     * batch insert
     *
     * @param detailList
     * @return
     */
    int batchInsert(@Param("detailList") List<ShortLinkDetailsPO> detailList);

    /**
     * Query distinct SMS templates from link_params JSON field
     *
     * @param apiCodeList API code list for filtering
     * @return List of distinct SMS template names
     */
    List<String> selectDistinctSmsTemplates(@Param("apiCodeList") List<String> apiCodeList);


    /**
     * Query short link details by rule codes (for statistics data)
     *
     * @param linkRuleCodes Link rule codes for filtering
     * @return List of details grouped by link_rule_code and sms_template with count
     */
    List<Map<String, Object>> selectDetailsByRuleCodes(@Param("linkRuleCodes") List<String> linkRuleCodes);

}
