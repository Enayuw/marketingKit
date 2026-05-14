package com.marketingkit.linkgo.infrastructure.service.linkvisitlog;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.linkgo.domain.linkvisitlog.service.IpBlacklistMonitorByCountryService;
import com.marketingkit.linkgo.infrastructure.db.mapper.IpBlacklistMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkVisitLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.IpBlacklistPO;
import com.marketingkit.linkgo.infrastructure.service.client.Internal.marketing.MarketingInnerApiClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * IP blacklist monitor by country service implementation
 *
 * New implementation logic:
 * 1. Process each country group separately
 * 2. Query data with specific apiCode list and threshold for each country
 *
 * Enablement Rules (Priority):
 * 1. Global=true, Country=true   : Country enabled, uses country config (falls back to global)
 * 2. Global=true, Country=false/unset : Country enabled, uses global config
 * 3. Global=false, Country=false/unset: Country disabled
 * 4. Global=false, Country=true  : Only this country enabled, uses country config
 *
 * @date 2026/04/21
 */
@Service
@Slf4j
public class IpBlacklistMonitorByCountryServiceImpl implements IpBlacklistMonitorByCountryService {

    @Resource
    private ShortLinkVisitLogMapper visitLogMapper;

    @Resource
    private IpBlacklistMapper ipBlacklistMapper;

    @Resource
    private MarketingInnerApiClient marketingInnerApiClient;

    // Default values
    private static final int DEFAULT_SINGLE_LINK_THRESHOLD = 15;
    private static final int DEFAULT_DISTINCT_TARGET_THRESHOLD = 3;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int monitorAndBlockAbnormalIps(LocalDate targetDate, JSONObject config) {
        Set<String> blockedIps = new HashSet<>();

        // Step 1: Parse config
        JSONObject linkgo = config.getJSONObject("linkgo");
        JSONObject ipBlacklistMonitor = linkgo.getJSONObject("ipBlacklistMonitor");
        Boolean globalEnabled = ipBlacklistMonitor.getBoolean("enabled");
        JSONObject global = ipBlacklistMonitor.getJSONObject("global");
        JSONObject globalRules = global != null ? global.getJSONObject("rules") : null;
        JSONArray countries = ipBlacklistMonitor.getJSONArray("countries");

        // Get global thresholds
        int globalSingleLinkThreshold = getIntOrDefault(globalRules, "singleLinkDailyThreshold", DEFAULT_SINGLE_LINK_THRESHOLD);
        int globalDistinctTargetThreshold = getIntOrDefault(globalRules, "distinctTargetKeyDailyThreshold", DEFAULT_DISTINCT_TARGET_THRESHOLD);

        log.warn("Global enabled: {}, thresholds - singleLink: {}, distinctTarget: {}",
                globalEnabled, globalSingleLinkThreshold, globalDistinctTargetThreshold);

        // Step 2: Process each country
        if (countries != null && !countries.isEmpty()) {
            for (int i = 0; i < countries.size(); i++) {
                JSONObject countryConfig = countries.getJSONObject(i);
                String countryCode = countryConfig.getString("countryCode");
                Boolean countryEnabled = countryConfig.getBoolean("enabled"); // may be null
                JSONObject countryRules = countryConfig.getJSONObject("rules");

                // Apply enablement rules to determine if we should process this country
                boolean shouldProcess = shouldProcessCountry(globalEnabled, countryEnabled);

                if (!shouldProcess) {
                    log.warn("Country {} skipped (globalEnabled={}, countryEnabled={})",
                            countryCode, globalEnabled, countryEnabled);
                    continue;
                }

                // Determine effective thresholds
                int countrySingleLinkThreshold;
                int countryDistinctTargetThreshold;
                if (countryEnabled == Boolean.TRUE) {
                    countrySingleLinkThreshold = getIntOrDefault(countryRules, "singleLinkDailyThreshold", globalSingleLinkThreshold);
                    countryDistinctTargetThreshold = getIntOrDefault(countryRules, "distinctTargetKeyDailyThreshold", globalDistinctTargetThreshold);
                } else {
                    countrySingleLinkThreshold = globalSingleLinkThreshold;
                    countryDistinctTargetThreshold = globalDistinctTargetThreshold;
                }

                log.warn("Country {} processed (globalEnabled={}, countryEnabled={}) - singleLink: {}, distinctTarget: {}",
                        countryCode, globalEnabled, countryEnabled,
                        countrySingleLinkThreshold, countryDistinctTargetThreshold);

                // Get apiCodes for this country
                List<String> apiCodes = getApiCodesByCountry(countryCode);
                if (apiCodes != null && !apiCodes.isEmpty()) {
                    log.warn("Country {}: {} apiCodes found, querying with thresholds", countryCode, apiCodes.size());

                    // Query and process single link exceeding ips
                    List<Map<String, Object>> singleLinkData = visitLogMapper.findIpExceedingSingleLinkLimitByApiCodes(
                            targetDate, apiCodes, countrySingleLinkThreshold);
                    processIpList(singleLinkData, blockedIps, countryCode, countrySingleLinkThreshold, "single link");

                    // Query and process distinct target key exceeding ips
                    List<Map<String, Object>> targetKeyData = visitLogMapper.findIpExceedingDifferentTargetKeyLimitByApiCodes(
                            targetDate, apiCodes, countryDistinctTargetThreshold);
                    processIpList(targetKeyData, blockedIps, countryCode, countryDistinctTargetThreshold, "distinct target keys");
                }
            }
        }

        return blockedIps.size();
    }

    /**
     * Process a list of IP data and add to blacklist if not already present
     */
    private void processIpList(List<Map<String, Object>> dataList, Set<String> blockedIps, String countryCode, int threshold, String ruleType) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }

        for (Map<String, Object> stat : dataList) {
            String ip = (String) stat.get("ip");
            String apiCode = (String) stat.get("apiCode");

            if (blockedIps.contains(ip)) {
                continue;
            }

            if (!isIpInBlacklist(ip)) {
                String reason;
                if ("single link".equals(ruleType)) {
                    Integer maxVisitCount = ((Number) stat.get("maxVisitCount")).intValue();
                    reason = String.format("Daily access to single link exceeds %d times (actual: %d times)",
                            threshold, maxVisitCount);
                } else {
                    Integer targetKeyCount = ((Number) stat.get("targetKeyCount")).intValue();
                    reason = String.format("Daily access to different phone numbers exceeds %d (actual: %d)",
                            threshold, targetKeyCount);
                }
                addToBlacklist(ip, reason);
                blockedIps.add(ip);
                log.warn("IP {} added to blacklist, reason: {}", ip, reason);
            }
        }
    }

    /**
     * Determine if a country should be processed based on enablement rules
     */
    private boolean shouldProcessCountry(Boolean globalEnabled, Boolean countryEnabled) {
        boolean globalIsTrue = globalEnabled == Boolean.TRUE;

        if (globalIsTrue) {
            // Scenario 1 & 2: global=true - process all countries regardless of countryEnabled
            return true;
        } else {
            // Global is false or null
            // Scenario 4: only process if country is explicitly true
            // Scenario 3: skip if country is false or unset
            return countryEnabled == Boolean.TRUE;
        }
    }

    /**
     * get apiCode list by country via external interface
     */
    @SuppressWarnings("unchecked")
    private List<String> getApiCodesByCountry(String countryCode) {
        List<String> apiCodes = new ArrayList<>();
        Result result = marketingInnerApiClient.getApiCodeListByCountry(countryCode);

        if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
            Object data = result.getData();
            if (data instanceof List<?>) {
                List<?> tempList = (List<?>) data;
                if (!tempList.isEmpty() && tempList.get(0) instanceof String) {
                    apiCodes = (List<String>) tempList;
                }
            }
        }
        return apiCodes;
    }

    /**
     * Check if IP is already in blacklist
     */
    private boolean isIpInBlacklist(String ip) {
        IpBlacklistPO existing = ipBlacklistMapper.findEnabledByIp(ip);
        return existing != null;
    }

    /**
     * Add IP to blacklist
     */
    private void addToBlacklist(String ip, String reason) {
        IpBlacklistPO blacklistPO = IpBlacklistPO.builder()
                .ip(ip)
                .invalidReason(reason)
                .delFlag(0)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        ipBlacklistMapper.insert(blacklistPO);
    }

    /**
     * Get int value from JSONObject, use default value if missing
     */
    private int getIntOrDefault(JSONObject json, String key, int defaultValue) {
        if (json == null || !json.containsKey(key)) {
            return defaultValue;
        }
        return json.getIntValue(key);
    }
}
