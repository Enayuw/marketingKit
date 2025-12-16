package com.marketingkit.linkgo.infrastructure.service.auth.impl;

import com.alibaba.fastjson.JSON;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.linkgo.domain.auth.AuthDomainService;
import com.marketingkit.linkgo.domain.auth.model.valobj.ThreeKeyEncryptEnum;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.infrastructure.context.ThreadContextInfo;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import com.marketingkit.linkgo.infrastructure.service.client.Internal.marketing.MarketingInnerApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * User information related service
 *
 * @create 2025-04-14 20:33
 */
@Service
@Slf4j
public class AuthDomainServiceImpl implements AuthDomainService {

    @Autowired
    private RedisClient redisService;

    @Autowired
    private MarketingInnerApiClient marketingInnerApiClient;

    @Override
    public String getUserApiCode() {
        String apiCode = null;
        MarketingUserDetail user = ThreadContextInfo.getUser();
        if (user != null) {
            List adminUser = user.getRoleList().stream().filter(marketingRole -> marketingRole.getId() == 1).collect(Collectors.toList());
            // Skip for super admin
            if (!CollectionUtils.isEmpty(adminUser)) {
                return apiCode;
            }
            apiCode = user.getApiCode();
        }
        return apiCode;
    }

    @Override
    public MarketingUserDetail getCacheAuthUser(String sessionId) {

        String result = redisService.get(sessionId, "app_session_prefix");
        if (!StringUtils.hasText(result)) {
            log.warn("[Session validation failed] User information is empty");
            return null;
        } else {
            MarketingUserDetail userDetail = (MarketingUserDetail) JSON.parseObject(result, MarketingUserDetail.class);
            redisService.expire(sessionId, "app_session_prefix", 1800);
            return userDetail;
        }
    }

    /**
     * Get merchant's 3k value encryption type
     *
     * @param apiCode
     * @return ThreeKeyEncryptEnum, default returns MD5
     */
    @Override
    public ThreeKeyEncryptEnum getThreeKeyEncryptType(String apiCode) {
        Result result = marketingInnerApiClient.getCustomerEncryptType(apiCode);
        if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
            return ThreeKeyEncryptEnum.getThreeKeyEncryptEnum((Integer) result.getData());
        }
        // Default is MD5
        return ThreeKeyEncryptEnum.md5;
    }


}
