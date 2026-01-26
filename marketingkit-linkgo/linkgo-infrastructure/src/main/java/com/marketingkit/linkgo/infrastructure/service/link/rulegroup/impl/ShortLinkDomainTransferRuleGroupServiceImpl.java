package com.marketingkit.linkgo.infrastructure.service.link.rulegroup.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marketingkit.common.constants.RedisKeyConstant;
import com.marketingkit.linkgo.domain.linkrule.enums.ShortDomainTypeEnum;
import com.marketingkit.linkgo.domain.linkrulegroup.ShortLinkTransferRuleGroupService;
import com.marketingkit.linkgo.domain.linkrulegroup.entity.ShortLinkTransferRuleGroup;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkDomainConfigMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkTransferRuleGroupMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDomainConfigPO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkTransferRuleGroupPO;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;

/**
 * @author Hua Qiang
 * @date 2025/10/28 11:05
 */

@Service
public class ShortLinkDomainTransferRuleGroupServiceImpl implements ShortLinkTransferRuleGroupService {

    @Resource
    private ShortLinkTransferRuleGroupMapper shortLinkTransferRuleGroupMapper;

    @Resource
    private ShortLinkDomainConfigMapper shortLinkDomainConfigMapper;

    @Resource
    private RedisClient redisClient;

    @Override
    public String createGroup(ShortLinkTransferRuleGroup group) {
        String string = System.nanoTime() + RandomStringUtils.randomAlphabetic(5);
        String lockKey = RedisKeyConstant.RULE_GROUP_CREATE_RULE.concat(":").concat("lock:group:create");
        redisClient.lock(lockKey, string);
        long count;
        int sum = 1;
        String groupCode;
        do {
            groupCode = RandomStringUtils.randomAlphanumeric(10);
            LambdaQueryWrapper<ShortLinkTransferRuleGroupPO> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ShortLinkTransferRuleGroupPO::getGroupCode, groupCode);
            count = shortLinkTransferRuleGroupMapper.selectCount(queryWrapper);
            sum++;
        } while (count > 0 && sum < 11);
        if (sum >= 10) {
            throw new RuntimeException("Failed to create group code");
        }
        LocalDate now = LocalDate.now();
        ShortLinkTransferRuleGroupPO groupPO = new ShortLinkTransferRuleGroupPO();
        groupPO.setGroupName(group.getGroupName());
        groupPO.setGroupCode(groupCode);
        groupPO.setSourceUrl(group.getSourceUrl());
        groupPO.setValidPeriodDay(group.getValidPeriodDay() == null ? (1000 * 365) : group.getValidPeriodDay());
        groupPO.setValidStartDate(StringUtils.isBlank(group.getValidStartDate()) ? now.toString() : group.getValidStartDate());
        groupPO.setTargetKey(group.getTargetKey());
        groupPO.setLongUrlType(group.getLongUrlType());
        groupPO.setParamRule(group.getParamRule());
        groupPO.setSysType(group.getSysType());
        try {
            shortLinkTransferRuleGroupMapper.insert(groupPO);
            ShortLinkDomainConfigPO domainConfigPO = new ShortLinkDomainConfigPO();
            domainConfigPO.setRuleGroupCode(groupCode);
            domainConfigPO.setShortDomain(group.getShortDomain());
            domainConfigPO.setShortDomainType(ShortDomainTypeEnum.SHORT_LINK_DOMAIN.getValue());
            domainConfigPO.setRequestType("2");
            domainConfigPO.setTransferType("1");
            shortLinkDomainConfigMapper.insert(domainConfigPO);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            redisClient.unlock(lockKey, string);
        }
        return groupPO.getGroupCode();
    }
}
