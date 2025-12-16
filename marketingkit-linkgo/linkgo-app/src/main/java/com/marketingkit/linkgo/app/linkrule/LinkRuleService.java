package com.marketingkit.linkgo.app.linkrule;

import com.marketingkit.common.model.result.Result;
import com.marketingkit.linkgo.domain.linkrule.dto.RuleNameCodeDTO;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkDomainVO;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.StatisticsOverallSummaryDTO;

import java.util.List;


public interface LinkRuleService {


   List<ShortLinkDomainVO> selectDomainByPage(String apiCode);

   Boolean saveOrUpdate(String jsonVo);

   Result delRule(Long id);

   PageResultReturnDTO selectTransferRuleByPage(String apiCode, String linkRuleName, String queryStartTime, String queryEndTime, int current, int size);

   PageResultReturnDTO selectRuleDetailByPage(String shortUrl, String linkRuleCode, String queryStartTime, String queryEndTime, int current, int size);

   Boolean createTask(String taskName, Integer dataSource, String exportHeaders, String fieldMapping, String queryCondition,
                      Long estimatedRows, String fileNameTemplate, String userName);

   /**
    * Get Statistics Overall Summary Only
    */
    StatisticsOverallSummaryDTO getStatisticsOverallSummary(String apiCode, List<String> linkRuleCodes, List<String> apiCodes,
                                                         String createStartDate, String createEndDate, Integer isValid, List<String> smsTemplate);

   /**
    * Get Statistics Data Only (without summary)
    */
   PageResultReturnDTO getStatisticsDataOnly(String apiCode, List<String> linkRuleCodes, List<String> apiCodes,
                                             String createStartDate, String createEndDate, Integer isValid,
                                             List<String> smsTemplate, int current, int size);

   /**
    * Export Statistics Data
    */
   byte[] exportStatisticsData(String apiCode, List<String> linkRuleCodes, List<String> apiCodes,
                              String createStartDate, String createEndDate, Integer isValid, List<String> smsTemplate, String language);

   /**
    * Search Rule Names
    */
   List<RuleNameCodeDTO> searchRuleNames(String apiCode, String keyword);

}
