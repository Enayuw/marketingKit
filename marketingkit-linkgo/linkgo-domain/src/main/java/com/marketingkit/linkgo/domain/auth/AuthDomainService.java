package com.marketingkit.linkgo.domain.auth;

import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import com.marketingkit.linkgo.domain.auth.model.valobj.ThreeKeyEncryptEnum;

public interface AuthDomainService {
    String getUserApiCode();

    MarketingUserDetail getCacheAuthUser(String sessionId);

    ThreeKeyEncryptEnum getThreeKeyEncryptType(String apiCode);

}
