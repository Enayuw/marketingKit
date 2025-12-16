package com.marketingkit.linkgo.infrastructure.context;

import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import lombok.Data;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@RequestScope
@Data
@Component
public class OptUser {
    private MarketingUserDetail userDetail;
}
