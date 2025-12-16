package com.marketingkit.linkgo.app.linkrulegroup.impl;

import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.linkgo.app.command.TransferRuleGroupCommand;
import com.marketingkit.linkgo.app.linkrulegroup.IShortLinkTransferRuleGroupService;
import com.marketingkit.linkgo.domain.linkrule.enums.LongUrlTypeEnum;
import com.marketingkit.linkgo.domain.linkrulegroup.ShortLinkTransferRuleGroupService;
import com.marketingkit.linkgo.domain.linkrulegroup.entity.ShortLinkTransferRuleGroup;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * Transferring rule group service implementation class
 * </p>
 *
 * @author DEFAULT
 * @since 2025-10-23
 */
@Service
public class ShortLinkTransferRuleGroupServiceImpl implements IShortLinkTransferRuleGroupService {


    @Resource
    private ShortLinkTransferRuleGroupService shortLinkTransferRuleGroupService;
    @Override
    public String createGroup(TransferRuleGroupCommand command) {
        ShortLinkTransferRuleGroup group = new ShortLinkTransferRuleGroup();
        if (command.getLongUrlType() != null) {
            if (LongUrlTypeEnum.FIXED_URL.getValue() == command.getLongUrlType()) {
                if (StringUtils.isBlank(command.getSourceUrl())) {
                    throw new BusinessException("Fixed long URL rule must have a source URL");
                }
            } else if (LongUrlTypeEnum.DYNAMICS_RL.getValue() == command.getLongUrlType()) {
                if (StringUtils.isBlank(command.getParamRule())) {
                    throw new BusinessException("Dynamic long URL rule must have a parameter rule");
                }
            }
        }
        if (StringUtils.isBlank(command.getParamRule())) {
            command.setParamRule("{\"mapper\":[]}");
        }
        BeanUtils.copyProperties(command, group);
        return shortLinkTransferRuleGroupService.createGroup(group);
    }
}
