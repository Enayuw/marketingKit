package com.marketingkit.linkgo.app.auth.impl;

import com.marketingkit.linkgo.app.auth.AuthAppService;
import com.marketingkit.linkgo.domain.auth.AuthDomainService;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * User information APP layer related service
 *
 * @create 2025-04-14 20:33
 */
@Service
public class AuthAppServiceImpl implements AuthAppService {


    @Resource
    AuthDomainService authDomainService;

    @Override
    public String getUserApiCode() {
        return authDomainService.getUserApiCode();
    }

    @Override
    public MarketingUserDetail getAppCacheAuthUser(String sessionId) {
        return authDomainService.getCacheAuthUser(sessionId);
    }
}
