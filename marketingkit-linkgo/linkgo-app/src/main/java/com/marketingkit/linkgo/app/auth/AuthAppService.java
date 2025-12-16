package com.marketingkit.linkgo.app.auth;

import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;

public interface AuthAppService {
    String getUserApiCode();


    MarketingUserDetail getAppCacheAuthUser(String sessionId);

}
