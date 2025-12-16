package com.marketingkit.linkgo.app.linkrule.service.impl;

import com.google.common.base.Splitter;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.linkgo.app.linkrule.LinkRuleService;
import com.marketingkit.linkgo.domain.linkdetails.service.LinkDetailsDomainService;
import com.marketingkit.linkgo.domain.linkdomain.LinkGoDoMainService;
import com.marketingkit.linkgo.domain.linkrule.dto.*;
import com.marketingkit.linkgo.domain.linkrule.service.LinkRuleDomainService;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkDomainVO;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkRuleDomainVO;
import com.marketingkit.linkgo.domain.linkvisitlog.service.LinkVisitLogDoMainService;
import com.marketingkit.linkgo.infrastructure.service.ExportI18nService;
import com.marketingkit.linkgo.infrastructure.service.client.Internal.marketing.MarketingInnerApiClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;

import javax.annotation.Resource;
import com.google.common.collect.Lists;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LinkRuleServiceImpl implements LinkRuleService {

    @Resource
    private LinkRuleDomainService linkRuleDomainService;

    @Resource
    private LinkGoDoMainService linkGoDoMainService;

    @Resource
    private LinkDetailsDomainService linkDetailsDomainService;

    @Resource
    private LinkVisitLogDoMainService linkVisitLogDoMainService;

    @Resource
    private MarketingInnerApiClient marketingInnerApiClient;

    @Resource
    ExportI18nService exportI18nService;

    @Override
    public List<ShortLinkDomainVO> selectDomainByPage(String apiCode) {

        List<ShortLinkDomainVO> linkDomainVOS = linkRuleDomainService.selectDomainList(apiCode);
        return linkDomainVOS;
    }

    @Override
    public Boolean saveOrUpdate(String vo) {
        return linkRuleDomainService.saveOrUpdate(vo);
    }

    @Override
    public Result delRule(Long id) {
        return linkRuleDomainService.delRule(id);
    }

    @Override
    public PageResultReturnDTO selectTransferRuleByPage(String apiCode, String linkRuleName, String queryStartTime, String queryEndTime, int current, int size) {
        return linkRuleDomainService.selectTransferRuleByPage(apiCode, linkRuleName, queryStartTime, queryEndTime, current, size);
    }

    @Override
    public PageResultReturnDTO selectRuleDetailByPage(String shortUrl, String linkRuleCode, String queryStartTime, String queryEndTime, int current, int size) {
        return linkGoDoMainService.selectRuleDetailByPage(shortUrl, linkRuleCode, queryStartTime, queryEndTime, current, size);
    }

    @Override
    public StatisticsOverallSummaryDTO getStatisticsOverallSummary(String apiCode, List<String> linkRuleCodes,
                                                                    List<String> apiCodes, String createStartDate,
                                                                    String createEndDate, Integer isValid,
                                                                    List<String> smsTemplate) {
        // Build query conditions
        List<String> authApiCodes = new ArrayList<>();
        if (apiCodes != null && !apiCodes.isEmpty()) {
            authApiCodes = apiCodes;
        } else if (StringUtils.isNotBlank(apiCode)) {
            authApiCodes = Splitter.on(",").splitToList(apiCode);
        }
        List<ShortLinkRuleDomainVO> filteredRules = linkRuleDomainService.getStatisticsOverallSummary(
                authApiCodes, linkRuleCodes, createStartDate, createEndDate, isValid);

        if (filteredRules.isEmpty()) {
            return new StatisticsOverallSummaryDTO();
        }

        // 2. Get the link_rule_code collection of these rules
        List<String> ruleCodes = filteredRules.stream()
                .map(ShortLinkRuleDomainVO::getLinkRuleCode)
                .collect(Collectors.toList());

        // 3. Use link_rule_code collection + SMS template name to query the access log table and calculate the statistics
        Map<String, Object> visitStats = linkVisitLogDoMainService.selectStatisticsSummaryByRuleCodesAndSmsTemplate(
                ruleCodes, smsTemplate);

        // 4. Build returns result
        StatisticsOverallSummaryDTO result = new StatisticsOverallSummaryDTO();

        if (visitStats != null) {
            // Total rule number: Number of link_rule_code deduplications found in the access log query
            Long totalRuleCount = (Long) visitStats.get("totalRuleCount");
            result.setTotalRuleCount(totalRuleCount != null ? totalRuleCount : 0L);

            // Average valid click-through rate: taken from the access log table
            BigDecimal averageEffectiveClickRate = (BigDecimal) visitStats.get("averageEffectiveClickRate");
            result.setAverageEffectiveClickRate(averageEffectiveClickRate != null ? averageEffectiveClickRate : BigDecimal.ZERO);

            // Total number of valid clicks: taken from the access log table
            Long totalEffectiveClickUserCount = (Long) visitStats.get("totalEffectiveClickUserCount");
            result.setTotalEffectiveClickUserCount(totalEffectiveClickUserCount != null ? totalEffectiveClickUserCount : 0L);

            // Average number of clicks: taken from the access log table
            BigDecimal averageClickCount = (BigDecimal) visitStats.get("averageClickCount");
            result.setAverageClickCount(averageClickCount != null ? averageClickCount : BigDecimal.ZERO);
        } else {
            result.setTotalRuleCount(0L);
            result.setAverageEffectiveClickRate(BigDecimal.ZERO);
            result.setTotalEffectiveClickUserCount(0L);
            result.setAverageClickCount(BigDecimal.ZERO);
        }

        return result;
    }

    @Override
    public PageResultReturnDTO getStatisticsDataOnly(String apiCode, List<String> linkRuleCodes,
                                                      List<String> apiCodes, String createStartDate,
                                                      String createEndDate, Integer isValid,
                                                      List<String> smsTemplate, int current, int size) {
        PageResultReturnDTO resultReturnDTO = new PageResultReturnDTO();

        // Build query conditions
        List<String> authApiCodes = new ArrayList<>();
        if (apiCodes != null && !apiCodes.isEmpty()) {
            authApiCodes = apiCodes;
        } else if (StringUtils.isNotBlank(apiCode)) {
            authApiCodes = Splitter.on(",").splitToList(apiCode);
        }

        // 1. Query rules by filters (apiCode + linkRuleCode + createTime + isValid)
        List<ShortLinkRuleDomainVO> filteredRules = linkRuleDomainService.getStatisticsOverallSummary(
                authApiCodes, linkRuleCodes, createStartDate, createEndDate, isValid);

        if (filteredRules.isEmpty()) {
            resultReturnDTO.setRecords(new ArrayList<>());
            resultReturnDTO.setTotal(0L);
            resultReturnDTO.setCurrent((long) current);
            resultReturnDTO.setSize((long) size);
            return resultReturnDTO;
        }

        // 2. Get rule codes
        List<String> ruleCodes = filteredRules.stream()
                .map(ShortLinkRuleDomainVO::getLinkRuleCode)
                .collect(Collectors.toList());

        // 3. Query short link details by rule codes (for smsTemplate and generatedCount)
        List<Map<String, Object>> detailsStats = linkDetailsDomainService.selectDetailsByRuleCodes(ruleCodes);

        // 4. Query visit statistics by rule codes and SMS template
        List<Map<String, Object>> visitStats = linkVisitLogDoMainService.selectVisitStatisticsByRuleCodesAndSmsTemplate(ruleCodes,
                smsTemplate);

        // 5. Build result data by matching rule + smsTemplate
        Map<String, ShortLinkStatisticsDataDTO> resultMap = new HashMap<>();

        // First, build a rule map for easy lookup
        Map<String, ShortLinkRuleDomainVO> ruleMap = filteredRules.stream()
                .collect(Collectors.toMap(ShortLinkRuleDomainVO::getLinkRuleCode, r -> r));

        // Process details stats (generate basic entries for each rule+smsTemplate)
        for (Map<String, Object> detail : detailsStats) {
            String linkRuleCode = (String) detail.get("linkRuleCode");
            String smsTemplateFromDetail = (String) detail.get("smsTemplate");
            Long generatedCount = (Long) detail.get("generatedCount");

            // Apply SMS template filter
            if (smsTemplate != null && !smsTemplate.isEmpty()
                    && (smsTemplateFromDetail == null || !smsTemplate.contains(smsTemplateFromDetail))) {
                continue;
            }

            String key = linkRuleCode + "|" + (smsTemplateFromDetail != null ? smsTemplateFromDetail : "");
            ShortLinkRuleDomainVO rule = ruleMap.get(linkRuleCode);

            if (rule != null) {
                ShortLinkStatisticsDataDTO dto = new ShortLinkStatisticsDataDTO();
                dto.setApiCode(rule.getApiCode());
                dto.setLinkRuleName(rule.getLinkRuleName());
                dto.setSmsTemplate(smsTemplateFromDetail);
                boolean isCurrentlyValid = rule.getValidStartDate() != null
                        && !rule.getValidStartDate().isBlank()
                        && rule.getValidEndDate() != null
                        && !rule.getValidEndDate().isBlank()
                        && isDateInRange(rule.getValidStartDate(), rule.getValidEndDate());
                dto.setIsValid(isCurrentlyValid ? 0 : 1);
                dto.setGeneratedShortLinkCount(generatedCount != null ? generatedCount : 0L);

                // Initialize visit stats to 0
                dto.setEffectiveClickUserCount(0L);
                dto.setEffectiveClickRate(BigDecimal.ZERO);
                dto.setAverageClickCount(BigDecimal.ZERO);

                resultMap.put(key, dto);
            }
        }

        // Process visit stats (update existing entries)
        for (Map<String, Object> visit : visitStats) {
            String linkRuleCode = (String) visit.get("linkRuleCode");
            String smsTemplateFromVisit = (String) visit.get("smsTemplate");
            Long effectiveClickUserCount = (Long) visit.get("effectiveClickUserCount");
            BigDecimal effectiveClickRate = (BigDecimal) visit.get("effectiveClickRate");
            BigDecimal averageClickCount = (BigDecimal) visit.get("averageClickCount");

            String key = linkRuleCode + "|" + (smsTemplateFromVisit != null ? smsTemplateFromVisit : "");
            ShortLinkStatisticsDataDTO dto = resultMap.get(key);

            if (dto != null) {
                dto.setEffectiveClickUserCount(effectiveClickUserCount != null ? effectiveClickUserCount : 0L);
                dto.setEffectiveClickRate(effectiveClickRate != null ? effectiveClickRate : BigDecimal.ZERO);
                dto.setAverageClickCount(averageClickCount != null ? averageClickCount : BigDecimal.ZERO);
            }
        }

        // Convert to list and sort
        List<ShortLinkStatisticsDataDTO> allRecords = new ArrayList<>(resultMap.values());
        allRecords.sort((a, b) -> {
            int cmp = a.getApiCode().compareTo(b.getApiCode());
            if (cmp == 0) {
                cmp = a.getLinkRuleName().compareTo(b.getLinkRuleName());
            }
            if (cmp == 0 && a.getSmsTemplate() != null && b.getSmsTemplate() != null) {
                cmp = a.getSmsTemplate().compareTo(b.getSmsTemplate());
            }
            return cmp;
        });

        // 6. Apply pagination
        int totalRecords = allRecords.size();
        int startIndex = (current - 1) * size;
        int endIndex = Math.min(startIndex + size, totalRecords);

        List<ShortLinkStatisticsDataDTO> paginatedRecords;
        if (startIndex < totalRecords) {
            paginatedRecords = allRecords.subList(startIndex, endIndex);
        } else {
            paginatedRecords = new ArrayList<>();
        }

        // Set return result
        resultReturnDTO.setRecords(paginatedRecords);
        resultReturnDTO.setTotal((long) totalRecords);
        resultReturnDTO.setCurrent((long) current);
        resultReturnDTO.setSize((long) size);

        return resultReturnDTO;
    }

    @Override
    public byte[] exportStatisticsData(String apiCode, List<String> linkRuleCodes, List<String> apiCodes,
                                       String createStartDate, String createEndDate, Integer isValid, List<String> smsTemplate, String language) {

        // Build query conditions
        List<String> authApiCodes = new ArrayList<>();
        if (apiCodes != null && !apiCodes.isEmpty()) {
            authApiCodes = apiCodes;
        } else if (StringUtils.isNotBlank(apiCode)) {
            authApiCodes = Splitter.on(",").splitToList(apiCode);
        }

        // Use optimized approach: same logic as statistics data interface
        List<ShortLinkStatisticsDataDTO> allRecords;
        // 1. Query rules by filters (apiCode + linkRuleCode + createTime + isValid)
        List<ShortLinkRuleDomainVO> filteredRules = linkRuleDomainService.getStatisticsOverallSummary(
                authApiCodes, linkRuleCodes, createStartDate, createEndDate, isValid);

        if (filteredRules.isEmpty()) {
            allRecords = new ArrayList<>();
        } else {
            // 2. Get rule codes
            List<String> ruleCodes = filteredRules.stream()
                    .map(ShortLinkRuleDomainVO::getLinkRuleCode)
                    .collect(Collectors.toList());

            // 3. Query short link details by rule codes (for smsTemplate and generatedCount)
            List<Map<String, Object>> detailsStats = linkDetailsDomainService.selectDetailsByRuleCodes(ruleCodes);

            // 4. Query visit statistics by rule codes and SMS template
            List<Map<String, Object>> visitStats = linkVisitLogDoMainService.selectVisitStatisticsByRuleCodesAndSmsTemplate(ruleCodes
                    , smsTemplate);

            // 5. Build result data by matching rule + smsTemplate (same logic as data interface)
            Map<String, ShortLinkStatisticsDataDTO> resultMap = new HashMap<>();

            // First, build a rule map for easy lookup
            Map<String, ShortLinkRuleDomainVO> ruleMap = filteredRules.stream()
                    .collect(Collectors.toMap(ShortLinkRuleDomainVO::getLinkRuleCode, r -> r));

            // Process details stats (generate basic entries for each rule+smsTemplate)
            for (Map<String, Object> detail : detailsStats) {
                String linkRuleCode = (String) detail.get("linkRuleCode");
                String smsTemplateFromDetail = (String) detail.get("smsTemplate");
                Long generatedCount = (Long) detail.get("generatedCount");

                // Apply SMS template filter
                if (smsTemplate != null && !smsTemplate.isEmpty()
                        && (smsTemplateFromDetail == null || !smsTemplate.contains(smsTemplateFromDetail))) {
                    continue;
                }

                String key = linkRuleCode + "|" + (smsTemplateFromDetail != null ? smsTemplateFromDetail : "");
                ShortLinkRuleDomainVO rule = ruleMap.get(linkRuleCode);

                if (rule != null) {
                    ShortLinkStatisticsDataDTO dto = new ShortLinkStatisticsDataDTO();
                    dto.setApiCode(rule.getApiCode());
                    dto.setLinkRuleName(rule.getLinkRuleName());
                    dto.setSmsTemplate(smsTemplateFromDetail);
                    // Determine whether the rule is valid: consistent with XML query logic
                    // isValid = 0: Valid (date is not empty and the current date is within the valid period)
                    // isValid = 1: Invalid (date is empty or the current date is not within the valid period)
                    boolean isCurrentlyValid = rule.getValidStartDate() != null
                            && !rule.getValidStartDate().isBlank()
                            && rule.getValidEndDate() != null
                            && !rule.getValidEndDate().isBlank()
                            && isDateInRange(rule.getValidStartDate(), rule.getValidEndDate());
                    dto.setIsValid(isCurrentlyValid ? 0 : 1);
                    dto.setGeneratedShortLinkCount(generatedCount != null ? generatedCount : 0L);
                    dto.setCreateTime(rule.getCreateTime());

                    // Initialize visit stats to 0
                    dto.setEffectiveClickUserCount(0L);
                    dto.setEffectiveClickRate(BigDecimal.ZERO);
                    dto.setAverageClickCount(BigDecimal.ZERO);

                    resultMap.put(key, dto);
                }
            }

            // Process visit stats (update existing entries)
            for (Map<String, Object> visit : visitStats) {
                String linkRuleCode = (String) visit.get("linkRuleCode");
                String smsTemplateFromVisit = (String) visit.get("smsTemplate");
                Long effectiveClickUserCount = (Long) visit.get("effectiveClickUserCount");
                BigDecimal effectiveClickRate = (BigDecimal) visit.get("effectiveClickRate");
                BigDecimal averageClickCount = (BigDecimal) visit.get("averageClickCount");

                String key = linkRuleCode + "|" + (smsTemplateFromVisit != null ? smsTemplateFromVisit : "");
                ShortLinkStatisticsDataDTO dto = resultMap.get(key);

                if (dto != null) {
                    dto.setEffectiveClickUserCount(effectiveClickUserCount != null ? effectiveClickUserCount : 0L);
                    dto.setEffectiveClickRate(effectiveClickRate != null ? effectiveClickRate : BigDecimal.ZERO);
                    dto.setAverageClickCount(averageClickCount != null ? averageClickCount : BigDecimal.ZERO);
                }
            }

            // Convert to list and sort
            allRecords = new ArrayList<>(resultMap.values());
            allRecords.sort((a, b) -> {
                int cmp = a.getApiCode().compareTo(b.getApiCode());
                if (cmp == 0) {
                    cmp = a.getLinkRuleName().compareTo(b.getLinkRuleName());
                }
                if (cmp == 0 && a.getSmsTemplate() != null && b.getSmsTemplate() != null) {
                    cmp = a.getSmsTemplate().compareTo(b.getSmsTemplate());
                }
                return cmp;
            });
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8)) {
            
            // Write UTF-8 BOM for better Excel compatibility
            outputStream.write(0xEF);
            outputStream.write(0xBB);
            outputStream.write(0xBF);

            // Add CSV header with internationalization (including SMS template)
            writer.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                    exportI18nService.getHeader("apiCode", language),
                    exportI18nService.getHeader("linkRuleName", language),
                    exportI18nService.getHeader("smsTemplate", language),
                    exportI18nService.getHeader("isValid", language),
                    exportI18nService.getHeader("generatedCount", language),
                    exportI18nService.getHeader("effectiveUserCount", language),
                    exportI18nService.getHeader("effectiveClickRate", language),
                    exportI18nService.getHeader("averageClickCount", language),
                    exportI18nService.getHeader("createTime", language)
            ));

            // Process data in batches to optimize memory usage
            int batchSize = 1000;
            for (int i = 0; i < allRecords.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, allRecords.size());
                List<ShortLinkStatisticsDataDTO> batch = allRecords.subList(i, endIndex);

                for (ShortLinkStatisticsDataDTO record : batch) {
                    String validText = record.getIsValid() != null && record.getIsValid() == 0 ?
                            exportI18nService.getFieldValue("valid", language) :
                            exportI18nService.getFieldValue("invalid", language);

                    String newApiCode = record.getApiCode() != null ? record.getApiCode() : "";
                    String linkRuleName = record.getLinkRuleName() != null ? record.getLinkRuleName() : "";
                    String newSmsTemplate = record.getSmsTemplate() != null ? record.getSmsTemplate() : "";
                    long generatedCount = record.getGeneratedShortLinkCount() != null ? record.getGeneratedShortLinkCount() : 0;
                    long effectiveUserCount = record.getEffectiveClickUserCount() != null ? record.getEffectiveClickUserCount() : 0;
                    double effectiveClickRate = record.getEffectiveClickRate() != null ? record.getEffectiveClickRate().doubleValue() : 0.0;
                    double averageClickCount = record.getAverageClickCount() != null ? record.getAverageClickCount().doubleValue() : 0.0;
                    String createTime = record.getCreateTime() != null ?
                            record.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "";

                    writer.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",%d,%d,\"%.2f%%\",%.2f,\"%s\"%n",
                            newApiCode, linkRuleName, newSmsTemplate, validText,
                            generatedCount, effectiveUserCount, effectiveClickRate, averageClickCount, createTime
                    ));
                }

                // Flush writer periodically to free memory
                writer.flush();
            }

            writer.flush();
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    @Override
    public Boolean createTask(String taskName, Integer dataSource, String exportHeaders, String fieldMapping, String queryCondition, Long estimatedRows, String fileNameTemplate, String userName) {
        try {

            List<CreateTaskData> taskDataList =
                linkRuleDomainService.assembleCreateTaskData(taskName, dataSource, exportHeaders, fieldMapping,
                    queryCondition, estimatedRows, fileNameTemplate, userName);

            if (taskDataList == null || taskDataList.isEmpty()) {
                log.error("No task data assembled for taskName={}", taskName);
                return Boolean.FALSE;
            }

            for (List<CreateTaskData> batch : Lists.partition(taskDataList, 500)) {
                log.info("Sending batch of tasks to marketing project: taskName={}, batchSize={}", 
                        taskName, batch.size());

                Result result = marketingInnerApiClient.createTask(batch);

                if (!ResultCode.SUCCESS.getValue().equals(result.getCode())) {
                    log.error("Failed to create tasks batch in marketing project: {}", result.getData());
                    return Boolean.FALSE;
                }
            }

            log.info("Successfully created all tasks: taskName={}, totalTasks={}", taskName, taskDataList.size());
            return Boolean.TRUE;

        } catch (Exception e) {
            log.error("Exception occurred when creating task: taskName={}, dataSource={}, userName={}",
                    taskName, dataSource, userName, e);
            return Boolean.FALSE;
        }
    }

    @Override
    public List<RuleNameCodeDTO> searchRuleNames(String apiCode, String keyword) {
        return linkRuleDomainService.searchRuleNames(apiCode, keyword);
    }

    /**
     * Checks whether the current date is within the specified date range.
     * The logic is consistent with the CURDATE() BETWEEN DATE(valid_start_date) AND DATE(valid_end_date) method in XML.
     *
     * @param startDateStr Start date string
     * @param endDateStr End date string
     * @return true - within the range, false - not within the range
     */
    private boolean isDateInRange(String startDateStr, String endDateStr) {
        LocalDate currentDate = LocalDate.now();
        // Extract the date portion, ignoring the time
        LocalDate startDate = LocalDate.parse(startDateStr.substring(0, 10));
        // Extract the date portion, ignoring the time
        LocalDate endDate = LocalDate.parse(endDateStr.substring(0, 10));

        return !currentDate.isBefore(startDate) && !currentDate.isAfter(endDate);
    }

}
