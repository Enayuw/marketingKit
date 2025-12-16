package com.marketingkit.linkgo.app.linkdomain;


import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkMessageDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

public interface LinkGoService {

    String createShortLink(String linkRuleCode, String apiCode, Map<String, Object> linkParams);

    String accessShortLink(String shortCode, HttpServletRequest request);

    BatchLinkResDTO createBatchShortLink(String linkRuleCode, String apiCode, String batchLinkParams);
}
