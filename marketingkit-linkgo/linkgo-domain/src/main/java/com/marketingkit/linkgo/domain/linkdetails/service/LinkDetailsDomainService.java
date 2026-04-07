package com.marketingkit.linkgo.domain.linkdetails.service;


import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkDetailsDTO;

import java.util.List;
import java.util.Map;

public interface LinkDetailsDomainService {

    /**
     * @param firstHost domain matching {@code short_domain}; must be non-blank (validated by caller, e.g. access layer)
     */
    ShortLinkDetailsDTO getShortLink(String shortCode, String firstHost, String clientIp, String userAgent);

    /**
     * Get SMS Templates
     */
    List<String> getSmsTemplates(String apiCode);

    List<Map<String, Object>> selectDetailsByRuleCodes(List<String> linkRuleCodes);

}
