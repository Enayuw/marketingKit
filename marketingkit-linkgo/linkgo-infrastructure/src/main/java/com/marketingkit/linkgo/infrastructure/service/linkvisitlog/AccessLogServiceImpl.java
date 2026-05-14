package com.marketingkit.linkgo.infrastructure.service.linkvisitlog;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.marketingkit.common.utils.AlertLog;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.linkgo.domain.common.enums.InterfaceCallStatusEnum;
import com.marketingkit.linkgo.domain.linkrule.service.LinkRuleDomainService;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkDomainVO;
import com.marketingkit.linkgo.domain.linkvisitlog.service.AccessLogService;
import com.marketingkit.linkgo.domain.linkrule.enums.LinkLengthTypeEnum;
import com.marketingkit.linkgo.domain.location.dto.GeoApiCodeDTO;
import com.marketingkit.linkgo.domain.location.dto.GeoAttribution;
import com.marketingkit.linkgo.domain.location.service.GeoLocationService;
import com.marketingkit.linkgo.infrastructure.config.InternationalConfig;
import com.marketingkit.linkgo.infrastructure.db.mapper.*;
import com.marketingkit.linkgo.infrastructure.db.po.*;
import com.marketingkit.linkgo.infrastructure.service.client.Internal.siyu.SiyuCallbackClient;
import com.marketingkit.linkgo.domain.callback.service.CustomerInterfaceConfigService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.RiskControlService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.UserAgentParseService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.DeviceInfo;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.RiskAssessmentResult;
import com.marketingkit.linkgo.infrastructure.service.http.HttpProxyClient;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.marketingkit.common.utils.DateTimeUtil.UTC_8;

/**
 * Short link access log processor
 *
 * @author allen.lee
 * @date 2025/4/11
 */
@Component
@Slf4j
public class AccessLogServiceImpl implements AccessLogService {

    @Value("${switch.ruleGroupCodeCallback:false}")
    private Boolean groupCallbackFlag;

    @Resource
    private HttpProxyClient httpProxyClient;

    @Value("${api.marketingInnerApi.getAreaPhoneConfigByApiCode:/area/getAreaPhoneConfigByApiCode}")
    private String getAreaPhoneConfigByApiCodeUrl;

    @Resource
    InternationalConfig internationalConfig;

    @Resource
    private ShortLinkVisitLogMapper visitLogMapper;

    @Resource
    private UaBlacklistMapper uaBlacklistMapper;

    @Resource
    private IpBlacklistMapper ipBlacklistMapper;

    @Resource
    private ShortLinkDetailsMapper shortLinkMapper;

    @Resource
    private SiyuCallbackClient siyuCallbackClient;

    @Resource
    private AbnormalAccessLogMapper abnormalAccessLogMapper;

    @Resource
    private CustomerInterfaceConfigService customerInterfaceConfigService;

    @Resource
    private GeoLocationService geoLocationService;

    @Resource
    private UserAgentParseService userAgentParseService;

    @Resource
    private RiskControlService riskControlService;

    @Resource
    private InterfaceCallLogMapper interfaceCallLogMapper;

    @Resource
    private LinkRuleDomainService linkRuleDomainService;

    /**
     * Process access log message
     *
     * @param message Message content
     * @return Processing result
     */
    @Override
    public Result<Boolean> handleAccessLog(String message) {

        Result<Boolean> result = new Result<>().setCode(ResultCode.SUCCESS.getValue()).setDate(false);

        try {
            if (log.isInfoEnabled()) {
                log.info("Start processing access log message: {}", message);
            }
            JSONObject logData = JSONUtil.parseObj(message);
            String userAgent = logData.getStr("userAgent");
            String userIp = logData.getStr("userIp");
            String referer = logData.getStr("referer");
            userIp = StringUtil.isNotBlank(userIp) ? userIp : "";
            userAgent = StringUtil.isNotBlank(userAgent) ? userAgent : "";
            // Call service to process log
            accessLog(logData, userIp, userAgent, referer);

            // Set processing success, false means no retry needed
            result.setDate(false);

            return result;
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Failed to process access log message! Error message: " + e.getMessage()), e);
            result.setCode(ResultCode.FAIL.getValue());
            return result;
        }
    }

    public void accessLog(JSONObject logData, String userIp, String userAgent, String referer) {
        try {
            // Get request ID - used for idempotency
            String reqId = logData.getStr("reqId");
            if (ObjectUtil.isEmpty(reqId)) {
                // If no request ID, generate one
                reqId = UUID.randomUUID().toString().replace("-", "");
                log.warn("Missing reqId in message, auto-generated: {}", reqId);
            }

            // Parse request info, check if it's a blacklisted invalid access
            String userAgentCause = getStatusByAgent(userAgent);
            String userIpCause = getStatusByIp(userIp);
            String failureCause = ObjectUtil.isNotEmpty(userAgentCause) ? userAgentCause : "";
            String failureCause1 = ObjectUtil.isNotEmpty(userIpCause) ? userIpCause : "";
            Integer status = (ObjectUtil.isNotEmpty(failureCause) || ObjectUtil.isNotEmpty(failureCause1)) ? 1 : 0;
            String resultFailureCause = failureCause + " " + failureCause1;
            // Build access log record
            String targetKey = logData.getStr("targetKey");
            String md5TargetKey = logData.getStr("md5TargetKey");
            String sha256TargetKey = logData.getStr("sha256TargetKey");
            String smsTemplate = logData.getStr("smsTemplate");
            String linkLengthType = logData.getStr("linkLengthType");
            LocalDateTime visitTime = LocalDateTime.parse(logData.getStr("accessTime"));

            // Parse User-Agent
            DeviceInfo parsedDeviceInfo = userAgentParseService.parse(userAgent);
            log.warn("Parsed device info: {}", parsedDeviceInfo);

            // Risk control detection
            RiskAssessmentResult riskResult = riskControlService.assessRisk(parsedDeviceInfo);

            LambdaQueryWrapper<ShortLinkDetailsPO> wrapper = new LambdaQueryWrapper();
            String linkRuleCode = logData.getStr("linkRuleCode");
            String apiCode = logData.getStr("apiCode");
            String shortCode = logData.getStr("shortCode");
            wrapper.eq(ShortLinkDetailsPO::getLinkRuleCode, linkRuleCode)
                    .eq(ShortLinkDetailsPO::getTargetKey, targetKey)
                    .eq(ShortLinkDetailsPO::getDelFlag, 0);
            List<ShortLinkDetailsPO> detailsPOList = shortLinkMapper.selectList(wrapper);
            ShortLinkDetailsPO detail = detailsPOList.get(0);
            Map<String, GeoAttribution> map = geoLocationService.getLocationByIps(apiCode, shortCode, userIp);
            GeoAttribution geoAttribution = new GeoAttribution();
            if (map != null){
                log.warn("Geo attribution result: apiCode -> {}, shortCode -> {}, ip -> {}, attribution -> {}",
                        apiCode, shortCode, userIp, map.get(userIp));
                geoAttribution = map.get(userIp);
            }
            String countryCode = geoAttribution.getCountryCode();
            Boolean isCountryMatch = isCountryMatch(apiCode, countryCode);
            Boolean isAbnormal = !isCountryMatch || riskResult.isAbnormal();
            String abnormalDeviceReason = riskResult.isAbnormal() ? riskResult.getAbnormalReason() : "";
            String abnormalIpReason = Boolean.TRUE.equals(isAbnormal) ? "Country code mismatch" : "";

            String abnormalReason = Stream.of(abnormalDeviceReason, abnormalIpReason)
                    .filter(s -> s != null && !s.isEmpty())
                    .collect(Collectors.joining(" && "));

            String ruleGroupCode = detail.getRuleGroupCode();
            String shortDomain = detail.getShortDomain();
            Byte webhookEnabled = detail.getWebhookEnabled();
            ShortLinkVisitLogPO visitLog = ShortLinkVisitLogPO.builder()
                    .reqId(reqId)
                    .shortUrl(shortCode)
                    .apiCode(apiCode)
                    .linkRuleCode(linkRuleCode)
                    .targetKey(targetKey)
                    .targetKeyMd5(md5TargetKey)
                    .targetKeySha256(sha256TargetKey)
                    .smsTemplate(smsTemplate)
                    .ip(userIp)
                    .originalCountry(geoAttribution.getOriginalCountry())
                    .originalRegion(geoAttribution.getOriginalRegion())
                    .originalCity(geoAttribution.getOriginalCity())
                    .countryCode(countryCode)
                    .country(geoAttribution.getCountryName())
                    .region(geoAttribution.getRegionName())
                    .city(geoAttribution.getCityName())
                    .dataSource(geoAttribution.getDataSource())
                    .status(status)
                    .failureCause(resultFailureCause)
                    .visitTime(visitTime)
                    .visitDate(visitTime.toLocalDate())
                    .uaAgent(userAgent)
                    .referer(referer)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .targetUrl(detail.getTargetUrl())
                    .browserName(parsedDeviceInfo.getBrowserName())
                    .browserVersion(parsedDeviceInfo.getBrowserVersion())
                    .osName(parsedDeviceInfo.getOsName())
                    .osVersion(parsedDeviceInfo.getOsVersion())
                    .deviceType(parsedDeviceInfo.getDeviceType())
                    .deviceBrand(parsedDeviceInfo.getDeviceBrand())
                    .deviceModel(parsedDeviceInfo.getDeviceModel())
                    .isAbnormal(Boolean.TRUE.equals(isAbnormal) ? 1 : 0)
                    .abnormalReason(Boolean.TRUE.equals(isAbnormal) ? abnormalReason : null)
                    .ruleGroupCode(ruleGroupCode)
                    .build();

            try {
                // Direct insert, using unique index for idempotency
                visitLogMapper.insert(visitLog);
                log.info("Access log recorded successfully: groupCallbackFlag:{}--reqId={}--webhookEnabled:{}"
                        , groupCallbackFlag, reqId, webhookEnabled);
                if (groupCallbackFlag) {
                    log.warn("sg&idn insertStepCallbackLog start--ruleGroupCode:{}--apiCode:{}", ruleGroupCode, apiCode);
                    ShortLinkDomainVO shortLinkDomainVO = linkRuleDomainService
                            .getRuleDetailByRuleGroupCode(apiCode, shortDomain, ruleGroupCode);
                    if (null == shortLinkDomainVO) {
                        log.warn("sg&idn shortLinkDomainVO is null--ruleGroupCode:{}--apiCode:{}-shortCode:{}--shortDomain:{}"
                                , ruleGroupCode, apiCode, shortCode, shortDomain);
                        return;
                    }
                    insertStepCallbackLog(visitLog, shortLinkDomainVO, detail, webhookEnabled);
                    log.warn("sg&idn insertStepCallbackLog end--ruleGroupCode:{}--apiCode:{}", ruleGroupCode, apiCode);
                } else {
                    // Execute callback asynchronously if needed based on link length type
                    executeCallbackIfNeeded(linkLengthType, visitLog);
                }
            } catch (Exception e) {
                // If it's a unique key constraint violation, the message has been processed, ensuring idempotency
                if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                    log.info("Access log already exists, skipping duplicate processing: reqId={}", reqId);
                } else {
                    // Throw other exceptions
                    throw e;
                }
            }
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Access log insertion failed! Error message: " + e.getMessage()), e);
        }
    }

    /**
     * Execute callback if needed based on link length type
     *
     * @param linkLengthType link length type
     * @param visitLog       visit log data
     */
    private void executeCallbackIfNeeded(String linkLengthType, ShortLinkVisitLogPO visitLog) {
        try {
            // Check if callback is needed based on link length type enum
            if (LinkLengthTypeEnum.needsCallback(linkLengthType)) {
                log.info("Link length type [{}] requires callback, executing Siyu callback for reqId={}",
                        linkLengthType, visitLog.getReqId());

                // Execute callback asynchronously to avoid blocking the main process
                try {
                    // Get callback URL from interface configuration
                    Result<String> callbackUrlResult = customerInterfaceConfigService.getCallbackUrl(visitLog.getApiCode());

                    if (ResultCode.SUCCESS.getValue().equals(callbackUrlResult.getCode())) {
                        String callbackUrl = callbackUrlResult.getData();
                        String mockInfo = callbackUrlResult.getMessage();
                        log.info("Got callback URL from interface config for apiCode {}: {}, mockInfo: {}",
                                visitLog.getApiCode(), callbackUrl, mockInfo);

                        // Execute callback using the obtained callbackUrl and mock info
                        Result<String> result = siyuCallbackClient.executeCallback(visitLog, callbackUrl, mockInfo);
                        if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
                            log.info("Siyu callback executed successfully for reqId={} with callbackUrl={}",
                                    visitLog.getReqId(), callbackUrl);
                        } else {
                            log.warn("Siyu callback failed for reqId={}, callbackUrl={}, result={}",
                                    visitLog.getReqId(), callbackUrl, result.getMessage());
                        }
                    } else {
                        log.warn("Failed to get callback URL from interface config for apiCode {}, skipping callback for reqId={}, error: {}",
                                visitLog.getApiCode(), visitLog.getReqId(), callbackUrlResult.getMessage());
                    }

                } catch (Exception asyncException) {
                    log.error("Async callback execution failed for reqId={}, error: {}",
                            visitLog.getReqId(), asyncException.getMessage(), asyncException);
                }

            } else {
                log.debug("Link length type [{}] does not require callback, skipping for reqId={}",
                        linkLengthType, visitLog.getReqId());
            }
        } catch (Exception e) {
            // Log error but don't throw to avoid affecting the main access log recording
            log.error("Failed to initiate callback for reqId={}, linkLengthType={}, error: {}",
                    visitLog.getReqId(), linkLengthType, e.getMessage(), e);
        }
    }

    /**
     * Check if UA is an invalid access
     *
     * @param userAgent UA string
     * @return Returns reason if invalid access, otherwise returns null
     */
    public String getStatusByAgent(String userAgent) {
        if (!StringUtils.hasLength(userAgent)) {
            return "Empty UA";
        }

        try {
            // Check prefix matching rules
            List<UaBlacklistPO> prefixRules = uaBlacklistMapper.findEnabledByMatchType((byte) 1);
            for (UaBlacklistPO rule : prefixRules) {
                if (userAgent.startsWith(rule.getUaPattern())) {
                    log.info("UA prefix match hit blacklist rule: {}", rule.getUaPattern());
                    return rule.getInvalidReason();
                }
            }

            // Check exact matching rules
            List<UaBlacklistPO> exactRules = uaBlacklistMapper.findEnabledByMatchType((byte) 2);
            for (UaBlacklistPO rule : exactRules) {
                if (userAgent.equals(rule.getUaPattern())) {
                    log.info("UA exact match hit blacklist rule: {}", rule.getUaPattern());
                    return rule.getInvalidReason();
                }
            }

            return null;
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Error occurred while checking UA status! Error message: " + e.getMessage()), e);
            return "UA check exception";
        }
    }

    /**
     * Check if IP is an invalid access
     *
     * @param ip IP address
     * @return Returns reason if invalid access, otherwise returns null
     */
    public String getStatusByIp(String ip) {
        if (!StringUtils.hasLength(ip)) {
            return "Empty IP";
        }

        try {
            IpBlacklistPO blacklistIp = ipBlacklistMapper.findEnabledByIp(ip);
            if (blacklistIp != null) {
                log.info("IP hit blacklist: {}", ip);
                return blacklistIp.getInvalidReason();
            }

            return null;
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Error occurred while checking IP status! Error message: " + e.getMessage()), e);
            return "IP check exception";
        }
    }


    /**
     * Process abnormal access message and save to database
     *
     * @param message abnormal access message (JSONObject)
     */
    public void processAbnormalAccessMessage(JSONObject message) {
        try {
            AbnormalAccessLogPO logPO = new AbnormalAccessLogPO();

            logPO.setReqId(message.getStr("reqId"));
            logPO.setIp(message.getStr("ip"));
            logPO.setUaAgent(message.getStr("uaAgent"));
            logPO.setShortCode(message.getStr("shortCode"));
            logPO.setAccessType(message.getStr("accessType"));
            logPO.setFailureCause(message.getStr("failureCause"));
            String visitTimeStr = message.getStr("visitTime");
            logPO.setVisitTime(LocalDateTime.parse(visitTimeStr));
            String requestUrl = message.getStr("requestUrl");
            logPO.setRequestUrl(requestUrl);
            String httpMethod = message.getStr("httpMethod");
            logPO.setHttpMethod(httpMethod);
            String referer = message.getStr("referer");
            logPO.setReferer(referer);
            Integer httpStatusCode = message.getInt("httpStatusCode");
            logPO.setHttpStatusCode(httpStatusCode);
            Long processingTime = message.getLong("processingTime");
            logPO.setProcessingTime(processingTime);
            logPO.setCreateTime(LocalDateTime.now());
            int result = abnormalAccessLogMapper.insert(logPO);

            if (result > 0) {
                log.debug("Successfully saved abnormal access log: reqId={}, ip={}, shortCode={}",
                        logPO.getReqId(), logPO.getIp(), logPO.getShortCode());
            } else {
                log.warn("Failed to save abnormal access log: reqId={}, ip={}, shortCode={}",
                        logPO.getReqId(), logPO.getIp(), logPO.getShortCode());
            }

        } catch (Exception e) {
            String reqId = message.getStr("reqId");
            String ip = message.getStr("ip");
            String shortCode = message.getStr("shortCode");

            log.error("Error processing abnormal access message: reqId={}, ip={}, shortCode={}, error={}",
                    reqId, ip, shortCode, e.getMessage(), e);

            // Re-throw to trigger RocketMQ retry mechanism
            throw new RuntimeException("Failed to process abnormal access message", e);
        }
    }


    public void insertStepCallbackLog(ShortLinkVisitLogPO visitLog
            , ShortLinkDomainVO shortLinkDomainVO
            , ShortLinkDetailsPO detail
            , Byte webhookEnabled) {
        String ruleGroupCode = visitLog.getRuleGroupCode();
        String apiCode = visitLog.getApiCode();
        String reqId = visitLog.getReqId();
        InterfaceCallLogPO callbackLog = new InterfaceCallLogPO();
        String requestParam = buildCallbackRequestParam(visitLog, shortLinkDomainVO, detail);
        callbackLog.setReqId(reqId);
        callbackLog.setUrl(visitLog.getTargetUrl());
        callbackLog.setRequestParam(requestParam);
        callbackLog.setStatus(InterfaceCallStatusEnum.PENDING.getCode());
        callbackLog.setRetryAttempt(0);
        callbackLog.setRuleGroupCode(ruleGroupCode);
        callbackLog.setApiCode(apiCode);
        callbackLog.setCreateTime(new Date());
        callbackLog.setUpdateTime(new Date());
        callbackLog.setWebhookEnabled(webhookEnabled);
        interfaceCallLogMapper.insert(callbackLog);
    }

    /**
     * Build callback request param
     */
    private String buildCallbackRequestParam(ShortLinkVisitLogPO visitLog
            , ShortLinkDomainVO shortLinkDomainVO
            , ShortLinkDetailsPO detail) {
        RobotAiCallbackDataDTO paramDto = new RobotAiCallbackDataDTO();
        String requestType = "1".equals(shortLinkDomainVO.getRequestType()) ? "http://" : "https://";
        String shortDomain = detail.getShortDomain();
        if (!shortDomain.endsWith("/")) {
            shortDomain = shortDomain + "/";
        }
        paramDto.setUrl(requestType + shortDomain + detail.getShortUrl());
        paramDto.setScene(detail.getTargetKey());
        paramDto.setMsgid(visitLog.getReqId());
//        paramDto.setSign();
        RobotAiCallbackRecord record = new RobotAiCallbackRecord();
        record.setId(visitLog.getId());
        record.setVisitTime(visitLog.getVisitTime().atZone(ZoneId.of(UTC_8)).toInstant().getEpochSecond());
        record.setIp(visitLog.getIp());
        record.setUserAgent(visitLog.getUaAgent());
        if(null != visitLog.getReferer()){
            record.setReferer(visitLog.getReferer());
        }
        record.setTargetUrl(visitLog.getTargetUrl());
        String linkParams = detail.getLinkParams();
        if(StringUtil.isNotBlank(linkParams)){
            record.setZ(linkParams);
        }
        record.setNewVisitor(Boolean.TRUE);
        record.setCountryCode(visitLog.getCountryCode());
        record.setCountry(visitLog.getCountry());
        record.setRegion(visitLog.getRegion());
        record.setCity(visitLog.getCity());
        record.setIsRobot(visitLog.getStatus()==0 ? Boolean.FALSE : Boolean.TRUE);
        record.setBrowser(visitLog.getBrowserName());
        record.setOs(visitLog.getOsName());
        record.setDevice(visitLog.getDeviceType());
        record.setIsAbnormal(visitLog.getIsAbnormal());
        record.setAbnormalReason(visitLog.getAbnormalReason());
//        record.setNetwork();
        paramDto.setRecord(record);
        String param = JSON.toJSONString(paramDto);
        return param;
    }

    public Boolean isCountryMatch(String apiCode, String countryCode) {
        String areaAbbreviation = "";
        JSONObject body;
        if (internationalConfig != null && !internationalConfig.isOpenType()) {
            areaAbbreviation = "CN";
        } else {
            GeoApiCodeDTO geoApiCodeDTO = new GeoApiCodeDTO();
            geoApiCodeDTO.setApiCode(apiCode);
            HashMap<String, String> map = httpProxyClient
                    .sendByCode(geoApiCodeDTO, getAreaPhoneConfigByApiCodeUrl,
                            false, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
            if ("200".equals(map.get("httpcode"))) {
                String content = map.get("content");
                if (content == null) {
                    return true;
                }
                body = JSONUtil.parseObj(content);
                log.warn("body={}", body);
                JSONObject dataStr = body.getJSONObject("data");
                if (dataStr == null) {
                    return true;
                }
                areaAbbreviation = dataStr.getStr("areaAbbreviation");
                if (areaAbbreviation == null) {
                    return true;
                }
            }
        }
        return areaAbbreviation.equals(countryCode);
    }
}