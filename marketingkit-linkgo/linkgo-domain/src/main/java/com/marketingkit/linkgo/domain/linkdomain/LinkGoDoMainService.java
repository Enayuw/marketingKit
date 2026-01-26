package com.marketingkit.linkgo.domain.linkdomain;


import cn.hutool.json.JSONObject;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkTransferRule;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;


public interface LinkGoDoMainService {

    String createShortLink(String apiCode, ShortLinkTransferRule rule, JSONObject jsonParams, String linkRuleCode,
                           String targetUrl);
    PageResultReturnDTO selectRuleDetailByPage(String shortUrl, String linkRuleCode,
                                               String queryStartTime, String queryEndTime, int current, int size);


    BatchLinkResDTO createBatchShortLink(String apiCode, ShortLinkTransferRule rule, String linkRuleCode, String batchLinkParams);


    /**
     * 2025/10/27 11:00
     * Create grouped short links
     */
    String createGroupShortLink(ShortLinkTransferRule rule, String paramStr,
                                String targetUrl, Integer keyLength,
                                String webhookScene, Boolean webhook, String phoneNumber);
}
