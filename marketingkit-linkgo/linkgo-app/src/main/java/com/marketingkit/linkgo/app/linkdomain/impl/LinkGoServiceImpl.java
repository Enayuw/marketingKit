package com.marketingkit.linkgo.app.linkdomain.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.marketingkit.common.constants.rocketmq.LinkAccessLogV2Constants;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.linkgo.app.linkvisitlog.impl.LinkVisitLogServiceImpl;
import com.marketingkit.linkgo.domain.linkdetails.service.LinkDetailsDomainService;
import com.marketingkit.linkgo.domain.linkdomain.LinkGoDoMainService;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkDetailsDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkTransferRule;
import com.marketingkit.linkgo.domain.linkrule.enums.LongUrlTypeEnum;
import com.marketingkit.linkgo.domain.linkrule.service.LinkRuleDomainService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.LinkVisitLogDoMainService;
import com.marketingkit.linkgo.infrastructure.constants.AbnormalAccessV2Constants;
import com.marketingkit.linkgo.infrastructure.util.GetUserIpUtil;
import com.marketingkit.linkgo.app.linkdomain.LinkGoService;
import com.marketingkit.linkgo.domain.common.enums.AbnormalAccessTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tech.dyna.rocketmq.rocketmq.template.RocketMqTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Short link service implementation class
 *
 * @author allen.lee
 * @date 2025/4/10
 */
@Slf4j
@Service
public class LinkGoServiceImpl implements LinkGoService {

    @Resource
    private LinkGoDoMainService linkGoDoMainService;

    @Resource
    private LinkRuleDomainService linkRuleDomainService;

    @Resource
    private LinkDetailsDomainService linkDetailsDomainService;

    @Resource
    private LinkVisitLogDoMainService linkVisitLogDoMainService;

    @Resource
    private RocketMqTemplate template;

    @Autowired
    private LinkVisitLogServiceImpl linkVisitLogServiceImpl;

    @Override
    public String createShortLink(String linkRuleCode, String apiCode, Map<String, Object> linkParams) throws BusinessException {
        // Parameter validation
        if (ObjectUtil.isEmpty(linkRuleCode)
                || ObjectUtil.isEmpty(apiCode)) {
            throw new BusinessException("Request parameters are empty");
        }
        JSONObject jsonParams = JSONUtil.parseObj(linkParams);
        ShortLinkTransferRule rule = linkRuleDomainService.getRuleDetail(apiCode, linkRuleCode);

        List<Integer> targetTypes = new ArrayList<>();
        targetTypes.add(LongUrlTypeEnum.FIXED_URL.getValue());
        targetTypes.add(LongUrlTypeEnum.DYNAMICS_RL.getValue());
        Boolean b = this.ruleType(Integer.valueOf(rule.getLongUrlType().toString()), targetTypes);
        if (!b) {
            throw new BusinessException(String.format("Link rule [%s] does not support this generation method", linkRuleCode));
        }

        linkRuleDomainService.isValidByRule(linkRuleCode, rule.getValidStartDate(), rule.getValidEndDate());

        String targetUrl = linkRuleDomainService.getSourceUrlByLongUrlType(rule.getSourceUrl(), rule.getParamRule(),
                jsonParams, rule.getLongUrlType());

        if(StringUtils.isEmpty(targetUrl)){
            throw new BusinessException(String.format("Required parameters are missing", rule.getParamRule()));
        }

        return linkGoDoMainService.createShortLink(apiCode, rule, jsonParams, linkRuleCode, targetUrl);
    }


    @Override
    public String accessShortLink(String shortCode, HttpServletRequest request) {
        long startTime = System.currentTimeMillis();
        String userIp = GetUserIpUtil.getUserIp(request);
        String userAgent = request.getHeader("User-Agent");
        String referer = request.getHeader("Referer");
        String firstHost = request.getHeader("First-Host");
        if (StringUtils.isBlank(firstHost)) {
            log.error("Short link access rejected: missing First-Host, shortCode={}, ip={}, userAgent={}",
                    shortCode, userIp, userAgent);
            throw new BusinessException(String.valueOf(HttpServletResponse.SC_BAD_REQUEST), "First-Host header is required");
        }
        firstHost = firstHost.trim();
        try {
            ShortLinkDetailsDTO shortLink = linkDetailsDomainService.getShortLink(shortCode, firstHost, userIp, userAgent);
            ShortLinkTransferRule rule = linkRuleDomainService.getRuleDetail(shortLink.getApiCode(), shortLink.getLinkRuleCode());
            linkRuleDomainService.isValidByRule(rule.getLinkRuleCode(), rule.getValidStartDate(), rule.getValidEndDate());
            if (ObjectUtil.isEmpty(rule)) {
                throw new BusinessException("No matching transfer rule found!");
            }

            JSONObject jsonObject = linkVisitLogDoMainService.assemblyAccessLog(shortLink, userIp, userAgent, referer);

            // Send short link access log message
//            template.syncSend(LinkAccessLogConstants.TOPIC, LinkAccessLogConstants.TAG_LINK_ACCESS_LOG, jsonObject.toString());
            template.syncSend(LinkAccessLogV2Constants.TOPIC, LinkAccessLogV2Constants.TAG_LINK_ACCESS_LOG, jsonObject.toString());

            // 5. Return target URL
            return shortLink.getTargetUrl();

        } catch (BusinessException e) {
            long processingTime = System.currentTimeMillis() - startTime;
            
            // Determine abnormal access type based on error message
            AbnormalAccessTypeEnum accessType = AbnormalAccessTypeEnum.INVALID_FORMAT;
            Integer statusCode = HttpServletResponse.SC_BAD_REQUEST;

            if (e.getMessage().contains("Request too frequent")) {
                accessType = AbnormalAccessTypeEnum.RATE_LIMIT;
                statusCode = HttpStatus.TOO_MANY_REQUESTS.value();
            }

            String requestUrl = request.getRequestURL() != null ? request.getRequestURL().toString() : null;
            String httpMethod = request.getMethod();

            JSONObject abnormalLog = linkVisitLogDoMainService.buildAbnormalAccessMessage(
                    userIp, userAgent, shortCode, requestUrl, httpMethod, referer,
                    accessType, e.getMessage(), statusCode, processingTime);

//            template.syncSend(AbnormalAccessConstants.TOPIC, AbnormalAccessConstants.TAG_ABNORMAL_ACCESS, abnormalLog.toString());
            template.syncSend(AbnormalAccessV2Constants.TOPIC, AbnormalAccessV2Constants.TAG_ABNORMAL_ACCESS, abnormalLog.toString());

            log.warn("Abnormal access detected: shortCode={}, ip={}, userAgent={}, error={}",
                    shortCode, userIp, userAgent, e.getMessage());
            
            // Re-throw the original exception
            throw e;
        }
    }


    @Override
    public BatchLinkResDTO createBatchShortLink(String linkRuleCode, String apiCode, String batchLinkParams) {
        // Parameter validation
        if (ObjectUtil.isEmpty(linkRuleCode)
                || ObjectUtil.isEmpty(apiCode)) {
            throw new BusinessException("Request parameters are empty");
        }

        ShortLinkTransferRule rule = linkRuleDomainService.getRuleDetail(apiCode, linkRuleCode);

        List<Integer> targetTypes = new ArrayList<>();
        targetTypes.add(LongUrlTypeEnum.DYNAMICS_RL_NOT_SPLICED.getValue());
        Boolean b = this.ruleType(Integer.valueOf(rule.getLongUrlType().toString()), targetTypes);
        if (!b) {
            throw new BusinessException(String.format("Link rule [%s] does not support this generation method", linkRuleCode));
        }

        linkRuleDomainService.isValidByRule(linkRuleCode, rule.getValidStartDate(), rule.getValidEndDate());
        return linkGoDoMainService.createBatchShortLink(apiCode, rule, linkRuleCode, batchLinkParams);
    }


    private Boolean ruleType(Integer ruleType, List<Integer> targetType) {
        return targetType.contains(ruleType);
    }

}
