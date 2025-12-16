package com.marketingkit.linkgo.app.linkdomain.group.impl;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.linkgo.app.command.CreateLinkGroupCommand;
import com.marketingkit.linkgo.app.linkdomain.group.LinkGoGroupService;
import com.marketingkit.linkgo.domain.linkdomain.LinkGoDoMainService;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkMessageDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkTransferRule;
import com.marketingkit.linkgo.domain.linkrule.service.LinkRuleDomainService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Hua Qiang
 * @date 2025/10/23 17:00
 */
@Service
public class LinkGoGroupServiceImpl implements LinkGoGroupService {

    @Resource
    private LinkGoDoMainService linkGoDoMainService;

    @Resource
    private LinkRuleDomainService linkRuleDomainService;

    @Value("${shortLinkCode.codeLengthCustomizeList:4,10}")
    private List<Integer> codeLengthCustomizeList;

    @Override
    public String createGroupShortLink(CreateLinkGroupCommand<CreateLinkGroupCommand.LinkInfo> command) {
        ShortLinkTransferRule rule = getGroupTransferRuleDetail(command);
        CreateLinkGroupCommand.LinkInfo linkInfo = command.getLinkParams();
        JSONObject jsonObject = null;
        String targetUrl = validateSourceUr(rule, linkInfo);
        CreateLinkGroupCommand.CustomParameter parameter = linkInfo.getCustomParameter();
        if (parameter != null) {
            if ("object".equals(parameter.type())) {
                if (parameter.properties() != null) {
                    jsonObject = JSONUtil.parseObj(parameter.properties());
                    targetUrl = linkRuleDomainService.getSourceUrlByLongUrlType(StringUtils.isBlank(rule.getSourceUrl())
                                    ? linkInfo.getTargetUrl() : rule.getSourceUrl(), rule.getParamRule(),
                            jsonObject, rule.getLongUrlType());
                }
            } else if ("string".equals(parameter.type())) {
                jsonObject = new JSONObject();
            } else {
                jsonObject = JSONUtil.parseObj(parameter.properties());
            }
        }
        return linkGoDoMainService.createGroupShortLink(rule, jsonObject, targetUrl
                , command.getKeyLength(), linkInfo.getWebhookScene(), linkInfo.getWebhook(), linkInfo.getPhoneNumber());
    }

    @Override
    public BatchLinkResDTO batchCreateGroupShortLink(CreateLinkGroupCommand<List<CreateLinkGroupCommand.LinkInfo>> command) {
        ShortLinkTransferRule rule = getGroupTransferRuleDetail(command);
        List<BatchLinkMessageDTO> batchLinkMessageDTOList = new ArrayList<>();
        BatchLinkResDTO batchLinkResDTO = new BatchLinkResDTO();
        batchLinkResDTO.setBatchLinkMessageDTOList(batchLinkMessageDTOList);
        List<CreateLinkGroupCommand.LinkInfo> linkItems = command.getLinkParams();
        for (CreateLinkGroupCommand.LinkInfo info : linkItems) {
            String targetUrl = validateSourceUr(rule, info);
            JSONObject jsonObject = null;
            CreateLinkGroupCommand.CustomParameter parameter = info.getCustomParameter();
            if (parameter != null) {
                if ("object".equals(parameter.type())) {
                    if (parameter.properties() != null) {
                        jsonObject = JSONUtil.parseObj(parameter.properties());
                        targetUrl = linkRuleDomainService.getSourceUrlByLongUrlType(StringUtils.isBlank(rule.getSourceUrl())
                                        ? info.getTargetUrl() : rule.getSourceUrl(), rule.getParamRule(),
                                jsonObject, rule.getLongUrlType());
                    }
                } else if ("string".equals(parameter.type())) {
                    jsonObject = new JSONObject();
                } else {
                    jsonObject = JSONUtil.parseObj(parameter.properties());
                }
            }
            String groupShortLink = linkGoDoMainService.createGroupShortLink(rule, jsonObject, targetUrl
                    , command.getKeyLength(), info.getWebhookScene(), info.getWebhook(), info.getPhoneNumber());
            BatchLinkMessageDTO batchLinkMessageDTO = new BatchLinkMessageDTO();
            batchLinkMessageDTO.setCell(info.getWebhookScene());
            batchLinkMessageDTO.setLongLinkUrl(targetUrl);
            batchLinkMessageDTO.setShortLinkUrl(groupShortLink);
            batchLinkMessageDTOList.add(batchLinkMessageDTO);
        }
        return batchLinkResDTO;
    }

    private String validateSourceUr(ShortLinkTransferRule rule, CreateLinkGroupCommand.LinkInfo info) {
        String sourceUrl = StringUtils.isBlank(rule.getSourceUrl()) ? info.getTargetUrl() : rule.getSourceUrl();
        if (StringUtils.isBlank(sourceUrl)) {
            throw new BusinessException("Source URL cannot be empty");
        }
        return sourceUrl;
    }

    private <T> ShortLinkTransferRule getGroupTransferRuleDetail(CreateLinkGroupCommand<T> command) {
        // Parameter validation
        validateParams(command);
        String groupCode = command.getGroupCode();
        String apiCode = command.getApiCode();
        String linkRuleCode = command.getLinkRuleCode();
        ShortLinkTransferRule params = new ShortLinkTransferRule();
        params.setRuleGroupCode(groupCode);
        params.setLinkRuleCode(linkRuleCode);
        params.setApiCode(apiCode);
        params.setShortDomain(command.getDomain());
        ShortLinkTransferRule rule = linkRuleDomainService.getGroupRuleDetail(params);
        linkRuleDomainService.isValidByRule(rule.getLinkRuleCode(), rule.getValidStartDate(), rule.getValidEndDate());
        return rule;
    }

    private <T> void validateParams(CreateLinkGroupCommand<T> command) {
        String groupCode = command.getGroupCode();
        // Parameter validation
        if (ObjectUtil.isEmpty(groupCode)) {
            throw new BusinessException("Request groupCode are empty");
        }
        String apiCode = command.getApiCode();
        if (ObjectUtil.isEmpty(apiCode)) {
            throw new BusinessException("Request apiCode are empty");
        }
        Integer keyLength = command.getKeyLength();
        if (keyLength != null && (keyLength < codeLengthCustomizeList.get(0) || keyLength > codeLengthCustomizeList.get(1))) {
            throw new BusinessException("Request keyLength must be between " + codeLengthCustomizeList.get(0)
                    + " and " + codeLengthCustomizeList.get(1));
        }
    }

}
