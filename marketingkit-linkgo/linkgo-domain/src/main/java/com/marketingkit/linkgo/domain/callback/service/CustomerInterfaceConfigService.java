package com.marketingkit.linkgo.domain.callback.service;

import com.marketingkit.common.model.result.Result;
import com.marketingkit.linkgo.domain.linkrule.vo.CustomerInterfaceConfigVO;

import java.util.List;


/**
 * Customer interface configuration domain service
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
public interface CustomerInterfaceConfigService {

    /**
     * Get callback URL for the specified API code
     * Handles mock scenarios if enabled
     * 
     * @param apiCode API code
     * @return callback URL result with mock handling
     */
    Result<String> getCallbackUrl(String apiCode);

    /**
     * Get callback URL for the specified API code
     * Handles mock scenarios if enabled
     *
     * @param apiCode API code
     * @param ruleGroupCode rule group code
     * @return callback URL result with mock handling
     */
    Result<String> getCallbackUrl(String apiCode, String ruleGroupCode);

    /**
     * Get callback URL for the specified API code
     * Handles mock scenarios if enabled
     * @return callback URL result with mock handling
     */
    List<CustomerInterfaceConfigVO> getListAll();
}
