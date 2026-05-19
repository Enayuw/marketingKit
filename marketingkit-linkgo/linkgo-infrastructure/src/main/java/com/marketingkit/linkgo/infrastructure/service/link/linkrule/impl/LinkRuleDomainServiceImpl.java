package com.marketingkit.linkgo.infrastructure.service.link.linkrule.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base62;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.base.Splitter;
import com.marketingkit.common.constants.RedisKeyConstant;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.enums.ServiceResultEnum;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.common.utils.DateTimeUtil;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.RuleNameCodeDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkStatisticResultDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkTransferRule;
import com.marketingkit.linkgo.domain.linkrule.enums.LongUrlTypeEnum;
import com.marketingkit.linkgo.domain.linkrule.enums.RuleStatusEnum;
import com.marketingkit.linkgo.domain.linkrule.enums.ShortDomainTypeEnum;
import com.marketingkit.linkgo.domain.linkrule.service.LinkRuleDomainService;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkDomainVO;
import com.marketingkit.linkgo.domain.linkrule.vo.ShortLinkRuleDomainVO;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.infrastructure.config.ParamMappingRule;
import com.marketingkit.linkgo.infrastructure.context.ThreadContextInfo;
import com.marketingkit.linkgo.infrastructure.db.enums.DataSourceEnum;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkDailyStatMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkDomainConfigMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkTransferRuleGroupMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkTransferRuleMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDailyStatPO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDomainConfigPO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkTransferRuleGroupPO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkTransferRulePO;
import com.marketingkit.linkgo.infrastructure.util.EntityOptServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * Short Link Rule Implementation Class
 *
 * @date 2025/4/10
 */
@Slf4j
@Service
public class LinkRuleDomainServiceImpl implements LinkRuleDomainService {

    @Resource
    private ShortLinkDomainConfigMapper shortLinkDomainConfigMapper;

    @Resource
    private ShortLinkTransferRuleMapper shortLinkTransferRuleMapper;

    @Resource
    private ShortLinkDailyStatMapper shortLinkDailyStatMapper;

    @Resource
    private RedisClient redisClient;

    @Resource
    private ShortLinkTransferRuleGroupMapper shortLinkTransferRuleGroupMapper;

    @Autowired
    EntityOptServiceImpl entityOptService;


    @Value("${international.type}")
    private String internationalType;


    @Override
    public List<ShortLinkDomainVO> selectDomainList(String apiCode) {
        LambdaQueryWrapper<ShortLinkDomainConfigPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShortLinkDomainConfigPO::getApiCode, apiCode);
        List<ShortLinkDomainConfigPO> resultList = shortLinkDomainConfigMapper.selectList(wrapper);
        // Later we'll use a third-party library modelmapper for copying
        List<ShortLinkDomainVO> resultVOList = resultList.stream().map(result -> {
            ShortLinkDomainVO shortLinkDomainVO = new ShortLinkDomainVO();
            BeanUtils.copyProperties(result, shortLinkDomainVO);
            return shortLinkDomainVO;
        }).collect(Collectors.toList());
        return resultVOList;
    }


    @Override
    public Boolean saveOrUpdate(String vo) {
        MarketingUserDetail user = ThreadContextInfo.getUser();
        ShortLinkTransferRulePO paramVO = JSON.parseObject(vo, ShortLinkTransferRulePO.class);
        if (Objects.isNull(paramVO.getId())) {
            // Insert
            ShortLinkTransferRulePO shortLinkTransferRule = new ShortLinkTransferRulePO();
            BeanUtils.copyProperties(paramVO, shortLinkTransferRule);
            shortLinkTransferRule.setLinkRuleCode(createRuleCode(paramVO.getLongUrlType()));
            shortLinkTransferRule.setOptUserId(Long.valueOf(user.getId()));
            shortLinkTransferRule.setOptUserName(user.getUserName());
            shortLinkTransferRuleMapper.insert(shortLinkTransferRule);

        } else {
            // Update
            ShortLinkTransferRulePO shortLinkTransferRule = shortLinkTransferRuleMapper.selectById(paramVO.getId());
            ShortLinkTransferRulePO update = new ShortLinkTransferRulePO();
            BeanUtils.copyProperties(paramVO, update);
            update.setOptUserId(Long.valueOf(user.getId()));
            update.setOptUserName(user.getUserName());
            shortLinkTransferRuleMapper.updateById(update);
            // Write modification record
            ShortLinkTransferRulePO newData = shortLinkTransferRuleMapper.selectById(paramVO.getId());
            entityOptService.writeOptLog(paramVO.getId(), newData, shortLinkTransferRule);

        }
        return Boolean.TRUE;
    }

    private String createRuleCode(Byte longUrlType) {
        String prefix = "";
        if (longUrlType.intValue() == LongUrlTypeEnum.FIXED_URL.getValue()) {
            prefix = "LG";
        } else {
            prefix = "LD";
        }
        if (internationalType.equals("open")) {
            prefix = prefix.concat("X");
        }
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String key = RedisKeyConstant.TRANSFER_CODE.concat(date);
        Long index = redisClient.incr(key);
        redisClient.expire(key, DateTimeUtil.getSecondsUntilNextDay());
        String incrStr = String.format("%04d", index);
        return prefix.concat(date).concat(incrStr);


    }

    @Override
    public Result delRule(Long id) {
        ShortLinkTransferRulePO shortLinkTransferRule = shortLinkTransferRuleMapper.selectById(id);
        if (shortLinkTransferRule == null) {
            return new Result<>().setCode(ResultCode.FAIL.getValue()).setMessage("This link rule does not exist");
        }
        shortLinkTransferRule.setIsDelete((byte) RuleStatusEnum.IS_DELETE.getValue());
        shortLinkTransferRule.setUpdateTime(LocalDateTime.now());
        shortLinkTransferRuleMapper.updateById(shortLinkTransferRule);
        return new Result().setCode(ResultCode.SUCCESS.getValue());
    }

    @Override
    public PageResultReturnDTO selectTransferRuleByPage(String apiCode, String linkRuleName, String queryStartTime, String queryEndTime, int current, int size) {
        PageResultReturnDTO resultReturnDTO = new PageResultReturnDTO();
        List<String> authApiCodes = new ArrayList<>();
        if (StringUtils.isNotBlank(apiCode)) {
            authApiCodes = Splitter.on(",").splitToList(apiCode);
        }
        Page<ShortLinkStatisticResultDTO> page = new Page<>(current, size);
        Page<ShortLinkStatisticResultDTO> statisticResultDTOPage = shortLinkTransferRuleMapper.selectStatisticByRule(page, authApiCodes, linkRuleName,
                queryStartTime, queryEndTime);
        List<ShortLinkStatisticResultDTO> shortLinkStatisticResultDTOList = statisticResultDTOPage.getRecords();
        // If records are empty, return
        if (CollectionUtils.isEmpty(shortLinkStatisticResultDTOList)) {
            BeanUtils.copyProperties(statisticResultDTOPage, resultReturnDTO);
            return resultReturnDTO;
        }
        List<String> ruleCodeList = shortLinkStatisticResultDTOList.stream().map(ShortLinkStatisticResultDTO::getLinkRuleCode)
                .collect(Collectors.toList());
        LambdaQueryWrapper<ShortLinkDailyStatPO> wrapper = new LambdaQueryWrapper();
        wrapper.in(ShortLinkDailyStatPO::getLinkRuleCode, ruleCodeList).eq(ShortLinkDailyStatPO::getStatDate, LocalDate.now().toString());
        List<ShortLinkDailyStatPO> todayStatResult = shortLinkDailyStatMapper.selectList(wrapper);
        Map<String, ShortLinkDailyStatPO> todayStatMap = todayStatResult.stream()
                .collect(Collectors.toMap(ShortLinkDailyStatPO::getLinkRuleCode, data -> data,
                        (oldValue, newValue) -> newValue));
        shortLinkStatisticResultDTOList.forEach(shortLinkStatisticResultDTO -> {
            String code = shortLinkStatisticResultDTO.getLinkRuleCode();
            ShortLinkDailyStatPO dailyStat = todayStatMap.get(code);
            if (!Objects.isNull(dailyStat)) {
                shortLinkStatisticResultDTO.setTodayUv(dailyStat.getUv());
                shortLinkStatisticResultDTO.setInvalidTodayPv(dailyStat.getInvalidPv());
                shortLinkStatisticResultDTO.setValidTodayPv(dailyStat.getPv());
                shortLinkStatisticResultDTO.setTodayPv(dailyStat.getPv() + dailyStat.getInvalidPv());

            }
            LocalDate endDate = LocalDate.parse(shortLinkStatisticResultDTO.getValidEndDate());
            LocalDate startDate = LocalDate.parse(shortLinkStatisticResultDTO.getValidStartDate());
            if (LocalDate.now().isAfter(startDate)) {
                startDate = LocalDate.now();
            }
            // Day difference +1 (including today)
            long betweenDays = startDate.until(endDate, ChronoUnit.DAYS) + 1;
            // Set remaining days to 0 if negative
            Long remainDay = Math.max(0, betweenDays);
            shortLinkStatisticResultDTO.setRemainDays(remainDay);
        });

        BeanUtils.copyProperties(statisticResultDTOPage, resultReturnDTO);
        return resultReturnDTO;
    }

    @Override
    public String getSourceUrlByLongUrlType(String sourceUrl, String paramRule, JSONObject linkParams, Byte longUrlType) {
        String targetSourceUrl = "";
        // Get corresponding rule from transfer rule table based on code
        Map<String, String> params = new HashMap<>();
        if (longUrlType.intValue() == LongUrlTypeEnum.FIXED_URL.getValue()
                || longUrlType.intValue() == LongUrlTypeEnum.DYNAMICS_RL_NOT_SPLICED.getValue()) {
            // Fixed long URL (check if required parameters exist, if yes use the parent link as the long link, save parameters and return, if not return validation failure)
            targetSourceUrl = sourceUrl;
        } else if (longUrlType.intValue() == LongUrlTypeEnum.DYNAMICS_RL.getValue()) {
            // Dynamic long URL (required parameter validation, if validation succeeds concatenate the long link, save parameters and return, if validation fails return validation failure)
            // Parameter mapping and validation

            // Get parameter mapping rules from param_rule field in rule table
            String paramRuleStr = paramRule;
            if (ObjectUtil.isEmpty(paramRuleStr)) {
                // If parameter rule is empty, use original URL directly
                targetSourceUrl = sourceUrl;
            } else {
                try {
                    // Convert JSON string to ParamMappingRule object
                    ParamMappingRule paramMappingRule = JSONUtil.toBean(paramRuleStr, ParamMappingRule.class);

                    // If mapping rules exist, perform parameter mapping and validation
                    if (paramMappingRule != null && paramMappingRule.getMapper() != null) {
                        for (ParamMappingRule.MappingItem mapper : paramMappingRule.getMapper()) {
                            String value = linkParams.getStr(mapper.getSourceKey());

                            // Required parameter validation
                            if (mapper.getIsMust() == 1 && ObjectUtil.isEmpty(value)) {
                                return targetSourceUrl;
                            }

                            if (ObjectUtil.isNotEmpty(value)) {
                                params.put(mapper.getTargetKey(), value);
                            }
                        }

                        // After parameter mapping and validation, concatenate the long link
                        targetSourceUrl = sourceUrl;
                        if (!params.isEmpty()) {
                            StringBuilder queryString = new StringBuilder("?");
                            boolean first = true;
                            for (Map.Entry<String, String> entry : params.entrySet()) {
                                if (!first) {
                                    queryString.append("&");
                                }
                                try {
                                    queryString.append(entry.getKey())
                                            .append("=")
                                            .append(java.net.URLEncoder.encode(entry.getValue(), "UTF-8"));
                                } catch (java.io.UnsupportedEncodingException ex) {
                                    // If encoding fails, use original value
                                    queryString.append(entry.getKey()).append("=").append(entry.getValue());
                                    log.warn("URL parameter encoding failed: {}={}", entry.getKey(), entry.getValue(), ex);
                                }
                                first = false;
                            }
                            targetSourceUrl += queryString.toString();
                        }
                    } else {
                        // If parsing fails, directly use original parameters to concatenate long link
                        targetSourceUrl = sourceUrl;
                        if (!ObjectUtil.isEmpty(linkParams)) {
                            StringBuilder queryString = new StringBuilder("?");
                            AtomicBoolean isFirst = new AtomicBoolean(true);
                            linkParams.forEach((key, value) -> {
                                if (value != null) {
                                    if (!isFirst.get()) {
                                        queryString.append("&");
                                    }
                                    try {
                                        queryString.append(key)
                                                .append("=")
                                                .append(java.net.URLEncoder.encode(value.toString(), "UTF-8"));
                                    } catch (java.io.UnsupportedEncodingException ex) {
                                        // If encoding fails, use original value
                                        queryString.append(key).append("=").append(value);
                                        log.warn("URL parameter encoding failed: {}={}", key, value, ex);
                                    }
                                    isFirst.set(false);
                                }
                            });
                            targetSourceUrl += queryString.toString();
                        }
                    }
                } catch (Exception e) {
                    log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                            "Failed to parse parameter rules: " + paramRuleStr + " Error message: " + e.getMessage()), e);
                    // If parsing fails, directly use original parameters to concatenate long link
                    targetSourceUrl = sourceUrl;
                    if (!ObjectUtil.isEmpty(linkParams)) {
                        StringBuilder queryString = new StringBuilder("?");
                        AtomicBoolean isFirst = new AtomicBoolean(true);
                        linkParams.forEach((key, value) -> {
                            if (value != null) {
                                if (!isFirst.get()) {
                                    queryString.append("&");
                                }
                                try {
                                    queryString.append(key)
                                            .append("=")
                                            .append(java.net.URLEncoder.encode(value.toString(), "UTF-8"));
                                } catch (java.io.UnsupportedEncodingException ex) {
                                    // If encoding fails, use original value
                                    queryString.append(key).append("=").append(value);
                                    log.warn("URL parameter encoding failed: {}={}", key, value, ex);
                                }
                                isFirst.set(false);
                            }
                        });
                        targetSourceUrl += queryString.toString();
                    }
                }
            }
        } else {
            throw new BusinessException("Long URL type does not match");
        }
        return targetSourceUrl;
    }

    @Override
    public ShortLinkTransferRule getRuleDetail(String apiCode, String linkRuleCode) {
        // Get corresponding rule from transfer rule table based on code
        LambdaQueryWrapper<ShortLinkTransferRulePO> wrapper = new LambdaQueryWrapper();
        wrapper.eq(ShortLinkTransferRulePO::getApiCode, apiCode)
                .eq(ShortLinkTransferRulePO::getLinkRuleCode, linkRuleCode)
                .eq(ShortLinkTransferRulePO::getIsDelete, 0);
        List<ShortLinkTransferRulePO> actionList = shortLinkTransferRuleMapper.selectList(wrapper);
        if (ObjectUtil.isEmpty(actionList) || actionList.size() != 1) {
            throw new BusinessException("No matching link rule found or multiple rules exist!");
        }
        ShortLinkTransferRulePO rulePO = actionList.get(0);
        ShortLinkTransferRule result = new ShortLinkTransferRule();
        BeanUtil.copyProperties(rulePO, result);
        return result;
    }

    @Override
    public ShortLinkDomainVO getRuleDetailByRuleGroupCode(String apiCode, String shortDomain, String ruleGroupCode) {
        LambdaQueryWrapper<ShortLinkDomainConfigPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShortLinkDomainConfigPO::getApiCode, apiCode)
                .eq(ShortLinkDomainConfigPO::getShortDomain, shortDomain)
                .eq(ShortLinkDomainConfigPO::getIsDelete, 0)
                .orderByDesc(ShortLinkDomainConfigPO::getCreateTime)
                .last("LIMIT 1");
        List<ShortLinkDomainConfigPO> resultList = shortLinkDomainConfigMapper.selectList(wrapper);
        if(null != resultList && resultList.size()>0){
            // Later we'll use a third-party library modelmapper for copying
            ShortLinkDomainVO shortLinkDomainVO = new ShortLinkDomainVO();
            BeanUtils.copyProperties(resultList.get(0), shortLinkDomainVO);
            return shortLinkDomainVO;
        }else{
            LambdaQueryWrapper<ShortLinkDomainConfigPO> wrapper1 = new LambdaQueryWrapper<>();
            wrapper1.eq(ShortLinkDomainConfigPO::getRuleGroupCode, ruleGroupCode)
                    .eq(ShortLinkDomainConfigPO::getShortDomain, shortDomain)
                    .eq(ShortLinkDomainConfigPO::getIsDelete, 0)
                    .orderByDesc(ShortLinkDomainConfigPO::getCreateTime)
                    .last("LIMIT 1");
            List<ShortLinkDomainConfigPO> resultList1 = shortLinkDomainConfigMapper.selectList(wrapper1);
            if(null != resultList1 && resultList1.size()>0){
                // Later we'll use a third-party library modelmapper for copying
                ShortLinkDomainVO shortLinkDomainVO = new ShortLinkDomainVO();
                BeanUtils.copyProperties(resultList1.get(0), shortLinkDomainVO);
                return shortLinkDomainVO;
            }
        }
        return null;
    }

    @Override
    public void isValidByRule(String linkRuleCode, String validStartDate, String validEndDate) {
        // Check validity period
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        if (ObjectUtil.isNotEmpty(validStartDate) && ObjectUtil.isNotEmpty(validEndDate)) {
            try {
                LocalDate startDate = LocalDate.parse(validStartDate, formatter);
                LocalDate endDate = LocalDate.parse(validEndDate, formatter);

                LocalDateTime now = LocalDateTime.now();
                LocalDateTime startDateTime = startDate.atStartOfDay();
                LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

                if (now.isBefore(startDateTime)) {
                    log.warn("Link not yet accessible: {}", linkRuleCode);
                    throw new BusinessException("Link is not yet active!");
                }
                if (now.isAfter(endDateTime)) {
                    log.warn("Link has expired: {}", linkRuleCode);
                    throw new BusinessException(String.valueOf(HttpServletResponse.SC_GONE), "Link has expired!");
                }
            } catch (DateTimeParseException e) {
                log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                        "Link validity period format parsing failed: startDate=" + validStartDate + ", endDate="+ validEndDate
                        + " Error message: " + e.getMessage()), e);
                throw new BusinessException("Link validity period format is incorrect!");
            }
        }
    }

    @Override
    public List<com.marketingkit.linkgo.domain.linkrule.dto.CreateTaskData> assembleCreateTaskData(String taskName, Integer dataSourceCode, String exportHeaders, String fieldMapping, String queryCondition, Long estimatedRows, String fileNameTemplate, String userName) {
        
        log.info("Start validating and assembling task data: taskName={}, dataSource={}, userName={}", taskName, dataSourceCode, userName);

        if (ObjectUtil.isEmpty(dataSourceCode)) {
            throw new BusinessException("The data source cannot be empty");
        }
        DataSourceEnum dataSourceEnum = getDataSourceEnum(dataSourceCode);
        if (dataSourceEnum == null) {
            throw new BusinessException("Invalid data source code");
        }

        if (StringUtils.isBlank(exportHeaders)) {
            throw new BusinessException("Export headers cannot be empty");
        }
        if (StringUtils.isBlank(fieldMapping)) {
            throw new BusinessException("Field mapping cannot be empty");
        }

        List<String> ruleCodeList = getrRuleCodeList(taskName, queryCondition, dataSourceCode);
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            throw new BusinessException("Failed to generate rule codes");
        }

        Map<String, String> apiCodeMap = shortLinkTransferRuleMapper.selectByRuleCodes(ruleCodeList).stream()
                .collect(Collectors.toMap(ShortLinkTransferRulePO::getLinkRuleCode,
                        ShortLinkTransferRulePO::getApiCode, (left, right) -> left));

        List<com.marketingkit.linkgo.domain.linkrule.dto.CreateTaskData> taskList = new ArrayList<>();
        
        for (String ruleCode : ruleCodeList) {
            String apiCode = apiCodeMap.get(ruleCode);
            if (StringUtils.isBlank(apiCode)) {
                log.warn("Rule code {} has no apiCode or does not exist", ruleCode);
                throw new BusinessException("Rule code " + ruleCode + " has no apiCode or does not exist");
            }

            // Get actual data count from marketing_link database
            Long count = shortLinkTransferRuleMapper.selectCountByRuleCode(ruleCode);
            if (count == null || count <= 0) {
                log.warn("Rule code {} has no data or does not exist", ruleCode);
                throw new BusinessException("Rule code " + ruleCode + " has no data or does not exist");
            }

            com.marketingkit.linkgo.domain.linkrule.dto.CreateTaskData task = new com.marketingkit.linkgo.domain.linkrule.dto.CreateTaskData();
            task.setRuleCode(ruleCode);
            task.setApiCode(apiCode);
            task.setDataSource(dataSourceEnum.getSourceCode());
            task.setExportHeaders(exportHeaders);
            task.setEstimatedRows(count);
            task.setUserName(userName);

            // JSON field serialization
            if (!ObjectUtil.isEmpty(fieldMapping)) {
                try {
                    com.alibaba.fastjson2.JSONObject jsonObject = com.alibaba.fastjson2.JSON.parseObject(fieldMapping);
                    task.setFieldMapping(jsonObject.toJSONString());
                } catch (JSONException e) {
                    task.setFieldMapping(fieldMapping);
                }
            }

            if (!ObjectUtil.isEmpty(queryCondition)) {
                try {
                    com.alibaba.fastjson2.JSONObject jsonObject = com.alibaba.fastjson2.JSON.parseObject(queryCondition);
                    task.setQueryCondition(jsonObject.toJSONString());
                } catch (JSONException e) {
                    task.setQueryCondition(queryCondition);
                }
            }

            taskList.add(task);
        }
        
        return taskList;
    }

    private DataSourceEnum getDataSourceEnum(Integer dataSourceCode) {
        try {
            return DataSourceEnum.getByCode(dataSourceCode);
        } catch (NumberFormatException e) {
            log.error("The data source code is in the wrong format: {}", dataSourceCode);
            return null;
        }
    }

    private List<String> getrRuleCodeList(String taskName, String queryConditionString, int dataSource) {
        try {
            List<String> ruleCodeList = new ArrayList<>();
            if (org.apache.commons.lang3.StringUtils.isNotBlank(taskName)) {
                ruleCodeList = Arrays.asList(taskName.split(","));
                return ruleCodeList;
            } else {
                com.alibaba.fastjson2.JSONObject queryCondition = JSON.parseObject(queryConditionString);
                if (ObjectUtil.isNotEmpty(queryCondition)) {
                    String queryStartTime = queryCondition.getString("queryStartTime");
                    String queryEndTime = queryCondition.getString("queryEndTime");
                    String linkRuleName = queryCondition.getString("linkRuleName");
                    ruleCodeList
                            = shortLinkTransferRuleMapper.selectRuleCodeListByRule(linkRuleName, queryStartTime, queryEndTime);
                    if (CollectionUtils.isEmpty(ruleCodeList)) {
                        return null;
                    }
                    return ruleCodeList;
                }
            }

            return null;

        } catch (Exception ex) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.BAOXIAN_SERVICEERROR.getCode(),
                    "Wrong to create the default task name! error message:" + ex.getMessage()), ex);
            return null;
        }
    }

    @Override
    public List<ShortLinkRuleDomainVO> getStatisticsOverallSummary(List<String> apiCodeList, List<String> linkRuleCodes,
                                                                   String createStartDate, String createEndDate, Integer isValid) {
        if (StringUtils.isNotBlank(createStartDate)) {
            createStartDate = createStartDate + " 00:00:00";
        }
        if (StringUtils.isNotBlank(createEndDate)) {
            createEndDate = createEndDate + " 23:59:59";
        }
        return shortLinkTransferRuleMapper.selectRulesByFilters(
                apiCodeList, linkRuleCodes, createStartDate, createEndDate, isValid);

    }

    @Override
    public List<RuleNameCodeDTO> searchRuleNames(String apiCode, String keyword) {
        try {
            // Build query conditions
            List<String> authApiCodes = new ArrayList<>();
            if (StringUtils.isNotBlank(apiCode)) {
                authApiCodes = Splitter.on(",").splitToList(apiCode);
            }

            // Query rule names with fuzzy search
            List<RuleNameCodeDTO> ruleNames = shortLinkTransferRuleMapper.searchRuleNames(authApiCodes, keyword);

            return ruleNames;
        } catch (Exception e) {
            log.error("Failed to search rule names", e);
            throw new RuntimeException("Failed to search rule names: " + e.getMessage());
        }
    }


    @Override
    public ShortLinkTransferRule getGroupRuleDetail(ShortLinkTransferRule shortLinkTransferRule) {
        String apiCode = shortLinkTransferRule.getApiCode();
        String ruleGroupCode = shortLinkTransferRule.getRuleGroupCode();
        String shortDomain = shortLinkTransferRule.getShortDomain();
        String linkRuleCode = shortLinkTransferRule.getLinkRuleCode();
        List<ShortLinkTransferRulePO> actionList = getGroupRulesByGroupCode(ruleGroupCode, apiCode, shortDomain, linkRuleCode);
        ShortLinkTransferRule rule = new ShortLinkTransferRule();
        LocalDate nowDate = LocalDate.now();
        if (actionList.isEmpty()) {
            if (StringUtils.isNotBlank(linkRuleCode)) {
                throw new BusinessException("The rule does not exist");
            }
            String rKey = RedisKeyConstant.RULE_GROUP_CREATE_RULE.concat(":").concat(ruleGroupCode).concat(":")
                    .concat(apiCode).concat(":").concat(Base62.encode(shortDomain));
            String value = System.nanoTime() + RandomStringUtils.randomAlphanumeric(10);
            try {
                // Lock to ensure that only one thread can create rules in high concurrency scenarios
                redisClient.lock(rKey, value);
                actionList = getGroupRulesByGroupCode(ruleGroupCode, apiCode, shortDomain, linkRuleCode);
                // Query again to ensure that no other thread created rules during the locking period
                if (actionList.isEmpty()) {
                    // Create rules
                    BeanUtils.copyProperties(groupCreateRules(
                            ruleGroupCode, apiCode, shortLinkTransferRule.getShortDomain(), nowDate), rule);
                    return rule;
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                throw new RuntimeException(e);
            } finally {
                redisClient.unlock(rKey, value);
            }
        }
        ShortLinkTransferRulePO shortLinkTransferRulePO = actionList.get(0);
        Byte isDelete = shortLinkTransferRulePO.getIsDelete();
        if ((byte) RuleStatusEnum.IS_DELETE.getValue() == isDelete) {
            throw new BusinessException(ServiceResultEnum.NO_RESOURCES_ALLOCATED);
        }
        BeanUtils.copyProperties(shortLinkTransferRulePO, rule);
        return rule;
    }

    /**
     * 2025/10/24 19:00
     * Get group rules by group code
     */
    private List<ShortLinkTransferRulePO> getGroupRulesByGroupCode(
            String ruleGroupCode, String apiCode, String shortDomain, String linkRuleCode) {
        LambdaQueryWrapper<ShortLinkTransferRulePO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShortLinkTransferRulePO::getApiCode, apiCode)
                .eq(ShortLinkTransferRulePO::getRuleGroupCode, ruleGroupCode)
                .eq(ShortLinkTransferRulePO::getShortDomain, shortDomain)
                .orderByDesc(ShortLinkTransferRulePO::getCreateTime)
                .select(ShortLinkTransferRulePO::getLinkRuleCode
                        , ShortLinkTransferRulePO::getRuleGroupCode
                        , ShortLinkTransferRulePO::getApiCode
                        , ShortLinkTransferRulePO::getLongUrlType
                        , ShortLinkTransferRulePO::getShortDomain
                        , ShortLinkTransferRulePO::getTargetKey
                        , ShortLinkTransferRulePO::getValidStartDate
                        , ShortLinkTransferRulePO::getValidEndDate
                        , ShortLinkTransferRulePO::getValidPeriodDay
                        , ShortLinkTransferRulePO::getIsDelete
                        , ShortLinkTransferRulePO::getSourceUrl
                        , ShortLinkTransferRulePO::getParamRule);
        if (StringUtils.isNotBlank(linkRuleCode)) {
            wrapper.eq(ShortLinkTransferRulePO::getLinkRuleCode, linkRuleCode);
        }
        return shortLinkTransferRuleMapper.selectList(wrapper);
    }

    /**
     * 2025/10/24 17:41
     * Create group rules
     */
    private ShortLinkTransferRulePO groupCreateRules(String ruleGroupCode, String apiCode, String shortDomain, LocalDate nowDate) {
        // Query group configuration
        LambdaQueryWrapper<ShortLinkTransferRuleGroupPO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ShortLinkTransferRuleGroupPO::getValidStartDate
                        , ShortLinkTransferRuleGroupPO::getGroupName
                        , ShortLinkTransferRuleGroupPO::getParamRule
                        , ShortLinkTransferRuleGroupPO::getSourceUrl
                        , ShortLinkTransferRuleGroupPO::getLongUrlType
                        , ShortLinkTransferRuleGroupPO::getValidPeriodDay
                        , ShortLinkTransferRuleGroupPO::getTargetKey)
                .eq(ShortLinkTransferRuleGroupPO::getGroupCode, ruleGroupCode)
                .eq(ShortLinkTransferRuleGroupPO::getIsDelete, RuleStatusEnum.NORMAL.getValue());
        ShortLinkTransferRuleGroupPO ruleGroupPO = shortLinkTransferRuleGroupMapper.selectOne(queryWrapper);
        if (ruleGroupPO == null) {
            throw new BusinessException(ServiceResultEnum.NO_GROUP_RESOURCE_CREATED);
        }
        // Query domain name configuration
        LambdaQueryWrapper<ShortLinkDomainConfigPO> select = new LambdaQueryWrapper<ShortLinkDomainConfigPO>()
                .eq(ShortLinkDomainConfigPO::getShortDomain, shortDomain)
                .eq(ShortLinkDomainConfigPO::getShortDomainType, ShortDomainTypeEnum.SHORT_LINK_DOMAIN.getValue())
                .eq(ShortLinkDomainConfigPO::getIsDelete, RuleStatusEnum.NORMAL.getValue());
        select.and(wrapper ->
                wrapper.eq(ShortLinkDomainConfigPO::getApiCode, apiCode).or().eq(ShortLinkDomainConfigPO::getRuleGroupCode, ruleGroupCode));
        long count = shortLinkDomainConfigMapper.selectCount(select);
        if (count < 1) {
            throw new BusinessException(ServiceResultEnum.NO_DOMAIN_CONFIG);
        }
        // Automatically create rules based on group information
        String paramRule = ruleGroupPO.getParamRule();
        String sourceUrl = ruleGroupPO.getSourceUrl();
        Byte longUrlType = ruleGroupPO.getLongUrlType();
        Integer validPeriodDay = ruleGroupPO.getValidPeriodDay();
        String targetKey = ruleGroupPO.getTargetKey();
        String validStartDate = ruleGroupPO.getValidStartDate();
        ShortLinkTransferRulePO nowRule = new ShortLinkTransferRulePO();
        nowRule.setApiCode(apiCode);
        nowRule.setLinkRuleName(ruleGroupPO.getGroupName() + "-DefaultRule");
        nowRule.setRuleGroupCode(ruleGroupCode);
        nowRule.setParamRule(paramRule);
        nowRule.setSourceUrl(sourceUrl);
        nowRule.setLongUrlType(longUrlType);
        nowRule.setValidPeriodDay(validPeriodDay);
        nowRule.setTargetKey(targetKey);
        nowRule.setValidStartDate(validStartDate);
        nowRule.setShortDomain(shortDomain);
        nowRule.setLinkRuleCode(createRuleCode(longUrlType));
        if (validPeriodDay != null) {
            nowRule.setValidEndDate((StringUtils.isBlank(validStartDate) ? nowDate
                    : LocalDate.parse(validStartDate)).plusDays(validPeriodDay).toString());
        }
        shortLinkTransferRuleMapper.insert(nowRule);
        return nowRule;
    }
}
