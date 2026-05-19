package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.marketingkit.linkgo.domain.linkrule.dto.*;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkRuleDomainVO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkTransferRulePO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Transfer rule table Mapper interface
 */
public interface ShortLinkTransferRuleMapper extends BaseMapper<ShortLinkTransferRulePO> {

    Page<ShortLinkStatisticResultDTO> selectStatisticByRule(Page<ShortLinkStatisticResultDTO> page, List<String> apiCodeList, String linkRuleName, String queryStartTime, String queryEndTime);

    List<String> selectRuleCodeListByRule(String linkRuleName, String queryStartTime, String queryEndTime);

    Long selectCountByRuleCode(@Param("linkRuleCode") String linkRuleCode);

    List<ShortLinkTransferRulePO> selectByRuleCodes(@Param("ruleCodeList") List<String> ruleCodeList);

    /**
     * Search rule names with fuzzy search
     */
    List<RuleNameCodeDTO> searchRuleNames(List<String> apiCodeList, String keyword);

    /**
     * Query rules by filters
     */
    List<ShortLinkRuleDomainVO> selectRulesByFilters(List<String> apiCodeList, List<String> linkRuleCodes,
                                                     String createStartDate, String createEndDate, Integer isValid);

}
