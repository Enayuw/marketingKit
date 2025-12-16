package com.marketingkit.linkgo.domain.linkrulegroup;

import com.marketingkit.linkgo.domain.linkrulegroup.entity.ShortLinkTransferRuleGroup;

/**
 * @author Hua Qiang
 * @date 2025/10/28 10:59
 */
public interface ShortLinkTransferRuleGroupService {

    /**
     * Create a new transfer rule group
     *
     * @param group ShortLinkTransferRuleGroup containing group details
     * @return The created group code
     */
    String createGroup(ShortLinkTransferRuleGroup group);
}
