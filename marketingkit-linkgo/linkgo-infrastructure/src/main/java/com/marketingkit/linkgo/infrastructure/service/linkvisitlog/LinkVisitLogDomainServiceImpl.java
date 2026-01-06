package com.marketingkit.linkgo.infrastructure.service.linkvisitlog;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.base.Splitter;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.common.utils.DateTimeUtil;
import com.marketingkit.linkgo.domain.common.enums.AbnormalAccessTypeEnum;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.*;
import com.marketingkit.linkgo.domain.linkvisitlog.service.LinkVisitLogDoMainService;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkVisitLogMapper;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Short Link Rule Implementation Class
 *
 * @date 2025/4/10
 */
@Slf4j
@Service
public class LinkVisitLogDomainServiceImpl implements LinkVisitLogDoMainService {

    @Value("${international.type}")
    private String internationalType;

    @Resource
    private ShortLinkVisitLogMapper shortLinkVisitLogMapper;

    @Override
    public StatisticsSummaryDTO getStatisticsSummary(String apiCode, String linkRuleCode, String startDate,
                                                     String endDate, Integer visitStatus, List<String> smsTemplate) {
        // Build query conditions
        List<String> authApiCodes = new ArrayList<>();
        if (StringUtils.isNotBlank(apiCode)) {
            authApiCodes = Splitter.on(",").splitToList(apiCode);
        }

        Map<String, Object> visitStats = shortLinkVisitLogMapper.selectStatisticsSummaryFromVisitLog(
                authApiCodes, linkRuleCode, startDate, endDate, visitStatus, smsTemplate);

        // 3. Build result
        StatisticsSummaryDTO result = new StatisticsSummaryDTO();
        Long totalUniqueShortLinkCount = (Long) visitStats.get("totalUniqueShortLinkCount");
        Long effectiveClickUserCount = (Long) visitStats.get("effectiveClickUserCount");
        Long effectiveClickCount = (Long) visitStats.get("effectiveClickCount");

        result.setTotalSentCount(totalUniqueShortLinkCount != null ? totalUniqueShortLinkCount : 0L);
        result.setEffectiveClickUserCount(effectiveClickUserCount != null ? effectiveClickUserCount : 0L);
        result.setEffectiveClickCount(effectiveClickCount != null ? effectiveClickCount : 0L);

        // 4. Calculate effective visit rate: Number of valid clicks/total number of creations
        if (totalUniqueShortLinkCount != null && totalUniqueShortLinkCount > 0 && effectiveClickUserCount != null) {
            BigDecimal rate = BigDecimal.valueOf(effectiveClickUserCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalUniqueShortLinkCount), 2, RoundingMode.HALF_UP);
            result.setEffectiveVisitRate(rate);
        } else {
            result.setEffectiveVisitRate(BigDecimal.ZERO);
        }

        return result;
    }


    @Override
    public PageResultReturnDTO getDetailDataOnly(String apiCode, String linkRuleCode, String startDate,
                                                 String endDate, Integer visitStatus, List<String> smsTemplate, int current, int size) {
        PageResultReturnDTO resultReturnDTO = new PageResultReturnDTO();

        // Build query conditions
        List<String> authApiCodes = new ArrayList<>();
        if (StringUtils.isNotBlank(apiCode)) {
            authApiCodes = Splitter.on(",").splitToList(apiCode);
        }

        // Paginated query for detail data
        Page<ShortLinkDetailDataDTO> page = new Page<>(current, size);
        Page<ShortLinkDetailDataDTO> detailResultDTOPage = shortLinkVisitLogMapper.selectDetailDataByPage(
                page, authApiCodes, linkRuleCode, startDate, endDate, visitStatus, smsTemplate);

        List<ShortLinkDetailDataDTO> records = detailResultDTOPage.getRecords();

        // Set return result (only detail data, no summary)
        resultReturnDTO.setRecords(records);
        resultReturnDTO.setTotal(detailResultDTOPage.getTotal());
        resultReturnDTO.setCurrent(detailResultDTOPage.getCurrent());
        resultReturnDTO.setSize(detailResultDTOPage.getSize());

        return resultReturnDTO;
    }


    @Override
    public Map<String, Object> selectStatisticsSummaryByRuleCodesAndSmsTemplate(List<String> linkRuleCodes,
                                                                                List<String> smsTemplateList) {
        return shortLinkVisitLogMapper.selectStatisticsSummaryByRuleCodesAndSmsTemplate(
                linkRuleCodes, smsTemplateList);

    }

    @Override
    public List<Map<String, Object>> selectVisitStatisticsByRuleCodesAndSmsTemplate(List<String> linkRuleCodes, List<String> smsTemplateList) {
        return shortLinkVisitLogMapper.selectVisitStatisticsByRuleCodesAndSmsTemplate(linkRuleCodes, smsTemplateList);
    }

    @Override
    public JSONObject assemblyAccessLog(ShortLinkDetailsDTO shortLink, String userIp, String userAgent, String referer) {
        String shortCode = shortLink.getShortUrl();
        if (StringUtil.isEmpty(shortCode)) {
            throw new BusinessException("Link does not exist!");
        }

        String requestId = UUID.randomUUID().toString().replace("-", "");
        JSONObject accessLog = new JSONObject();
        accessLog.set("reqId", requestId);
        accessLog.set("shortCode", shortCode);
        accessLog.set("linkRuleCode", shortLink.getLinkRuleCode());
        accessLog.set("apiCode", shortLink.getApiCode());
        accessLog.set("targetKey", shortLink.getTargetKey());
        accessLog.set("md5TargetKey", shortLink.getTargetKeyMd5());
        accessLog.set("sha256TargetKey", shortLink.getTargetKeySha256());
        if (StringUtil.isNotBlank(shortLink.getLinkParams())) {
            if (JSONUtil.isTypeJSONObject(shortLink.getLinkParams())) {
                String smsTemplate = JSONUtil.parseObj(shortLink.getLinkParams()).getStr("smsTemplate");
                accessLog.set("smsTemplate", smsTemplate);
                String linkLengthType = JSONUtil.parseObj(shortLink.getLinkParams()).getStr("linkLengthType");
                accessLog.set("linkLengthType", linkLengthType);
            }
        }
        accessLog.set("userIp", userIp);
        accessLog.set("userAgent", userAgent);
        accessLog.set("referer", referer);
        if (internationalType.equals("open")) {
            accessLog.set("accessTime", DateTimeUtil.getUtc8Time().toString());
        }else{
            accessLog.set("accessTime", LocalDateTime.now().toString());
        }
        return accessLog;

    }

    @Override
    public JSONObject buildAbnormalAccessMessage(
            String userIp,
            String userAgent,
            String shortCode,
            String requestUrl,
            String httpMethod,
            String referer,
            AbnormalAccessTypeEnum accessType,
            String errorMessage,
            Integer httpStatusCode,
            Long processingTime) {

        String requestId = UUID.randomUUID().toString().replace("-", "");

        JSONObject abnormalLog = new JSONObject();

        abnormalLog.set("reqId", requestId);
        abnormalLog.set("ip", userIp);
        abnormalLog.set("uaAgent", userAgent);
        abnormalLog.set("shortCode", shortCode);
        abnormalLog.set("accessType", accessType.getCode());
        abnormalLog.set("failureCause", errorMessage);
        abnormalLog.set("visitTime", LocalDateTime.now().toString());
        abnormalLog.set("requestUrl", requestUrl);
        abnormalLog.set("httpMethod", httpMethod);
        abnormalLog.set("referer", referer);
        abnormalLog.set("httpStatusCode", httpStatusCode);
        abnormalLog.set("processingTime", processingTime);
        return abnormalLog;
    }


}

