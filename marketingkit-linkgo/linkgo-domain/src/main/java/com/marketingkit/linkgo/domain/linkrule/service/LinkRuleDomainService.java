package com.marketingkit.linkgo.domain.linkrule.service;

import cn.hutool.json.JSONObject;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.RuleNameCodeDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkTransferRule;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkDomainVO;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkRuleDomainVO;

import java.util.List;

public interface LinkRuleDomainService {

    List<ShortLinkDomainVO> selectDomainList(String apiCode);

    Boolean saveOrUpdate(String vo);

    Result delRule(Long id);

    PageResultReturnDTO selectTransferRuleByPage(String apiCode, String linkRuleName, String queryStartTime, String queryEndTime, int current, int size);

    String getSourceUrlByLongUrlType(String sourceUrl, String paramRule, JSONObject linkParams, Byte longUrlType);

    ShortLinkTransferRule getRuleDetail(String apiCode, String linkRuleCode);

    ShortLinkDomainVO getRuleDetailByRuleGroupCode(String apiCode, String shortDomain, String ruleGroupCode);

    void isValidByRule(String linkRuleCode, String validStartDate, String validEndDate);

    List<com.marketingkit.linkgo.domain.linkrule.dto.CreateTaskData> assembleCreateTaskData(String taskName, Integer dataSource, String exportHeaders, String fieldMapping, String queryCondition,
                                     Long estimatedRows, String fileNameTemplate, String userName);

    List<ShortLinkRuleDomainVO> getStatisticsOverallSummary(List<String> apiCodeList, List<String> linkRuleCodes,
                                                            String createStartDate, String createEndDate, Integer isValid);

    /**
     * Search Rule Names
     */
    List<RuleNameCodeDTO> searchRuleNames(String apiCode, String keyword);


    /**
     * 2025/10/28 14:29
     * Get the details of the transfer rule in the link transfer rule group
     */
    ShortLinkTransferRule getGroupRuleDetail(ShortLinkTransferRule shortLinkTransferRule);
}
