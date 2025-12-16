package com.marketingkit.linkgo.domain.linkdetails.service;


import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkDetailsDTO;

import java.util.List;
import java.util.Map;

public interface LinkDetailsDomainService {

    ShortLinkDetailsDTO getShortLink(String shortCode, String clientIp, String userAgent);

    /**
     * Get SMS Templates
     */
    List<String> getSmsTemplates(String apiCode);

    List<Map<String, Object>> selectDetailsByRuleCodes(List<String> linkRuleCodes);

}
