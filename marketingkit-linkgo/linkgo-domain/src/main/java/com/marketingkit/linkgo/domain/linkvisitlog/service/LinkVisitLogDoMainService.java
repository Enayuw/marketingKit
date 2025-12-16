package com.marketingkit.linkgo.domain.linkvisitlog.service;


import cn.hutool.json.JSONObject;
import com.marketingkit.linkgo.domain.common.enums.AbnormalAccessTypeEnum;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkDetailsDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.StatisticsSummaryDTO;


import java.util.List;
import java.util.Map;


public interface LinkVisitLogDoMainService {

    /**
     * Get Statistics Summary Only
     */
    StatisticsSummaryDTO getStatisticsSummary(String apiCode, String linkRuleCode, String startDate,
                                            String endDate, Integer visitStatus, List<String> smsTemplate);

    /**
     * Get Detail Data Only (without summary)
     */
    PageResultReturnDTO getDetailDataOnly(String apiCode, String linkRuleCode, String startDate,
                                        String endDate, Integer visitStatus, List<String> smsTemplate, int current, int size);

    /**
     * Query statistics summary by rule codes and SMS template (for new statistics logic)
     */
    Map<String, Object> selectStatisticsSummaryByRuleCodesAndSmsTemplate(List<String> linkRuleCodes, List<String> smsTemplateList);


    List<Map<String, Object>> selectVisitStatisticsByRuleCodesAndSmsTemplate(List<String> linkRuleCodes, List<String> smsTemplateList);


    JSONObject assemblyAccessLog(ShortLinkDetailsDTO shortLink, String userIp, String userAgent, String referer);

    JSONObject buildAbnormalAccessMessage(String userIp,
                                          String userAgent,
                                          String shortCode,
                                          String requestUrl,
                                          String httpMethod,
                                          String referer,
                                          AbnormalAccessTypeEnum accessType,
                                          String errorMessage,
                                          Integer httpStatusCode,
                                          Long processingTime);
}
