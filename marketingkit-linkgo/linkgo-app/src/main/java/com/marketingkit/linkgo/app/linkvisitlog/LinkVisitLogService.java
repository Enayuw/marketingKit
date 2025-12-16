package com.marketingkit.linkgo.app.linkvisitlog;

import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.StatisticsSummaryDTO;

import java.util.List;


public interface LinkVisitLogService {

   /**
    * Get Statistics Summary Only
    */
   StatisticsSummaryDTO getStatisticsSummary(String apiCode, String linkRuleCode, String startDate,
                                           String endDate, Integer visitStatus, List<String> smsTemplate);

   /**
    * Get Detail Data Only
    */
   PageResultReturnDTO getDetailData(String apiCode, String linkRuleCode, String startDate,
                                   String endDate, Integer visitStatus, List<String> smsTemplate, int current, int size);

}
