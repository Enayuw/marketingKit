package com.marketingkit.linkgo.scheduler.job;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.dangdang.ddframe.job.api.JobExecutionMultipleShardingContext;
import com.dangdang.ddframe.job.plugin.job.type.simple.AbstractSimpleElasticJob;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.linkgo.domain.linkvisitlog.service.IpBlacklistMonitorByCountryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;

/**
 * IP blacklist monitor by country scheduled job
 * Periodically analyze visit logs and add IPs to blacklist that meet the following conditions:
 * 1. IP accessing the same short link more than specified times in one day
 * 2. IP accessing more than specified number of different target_key (phone numbers) in one day
 *
 * Default behavior (no config or empty config):
 *   - enabled=true
 *   - global rules: singleLinkDailyThreshold=15, distinctTargetKeyDailyThreshold=3
 *   - MX country configured (uses global rules)
 *
 * @date 2026/04/21
 * @see IpBlacklistMonitorByCountryService for enablement rules
 */
@Component
@Slf4j
public class IpBlacklistMonitorByCountryJob extends AbstractSimpleElasticJob {

    private static final String TITLE = "【IpBlacklistMonitorByCountryJob】";

    // Default values
    private static final boolean DEFAULT_ENABLED = false;
    private static final int DEFAULT_SINGLE_LINK_THRESHOLD = 15;
    private static final int DEFAULT_DISTINCT_TARGET_THRESHOLD = 5;

    @Value("${linkgo.ip-blacklist-monitor.config-json:}")
    private String configJson;

    @Resource
    private IpBlacklistMonitorByCountryService ipBlacklistMonitorByCountryService;

    @Override
    public void process(JobExecutionMultipleShardingContext context) {
        try {
            // Get or create default config
            JSONObject config = getOrCreateDefaultConfig();

            // Check if we should run: either global enabled, or any country explicitly enabled
            JSONObject linkgo = config.getJSONObject("linkgo");
            JSONObject ipBlacklistMonitor = linkgo.getJSONObject("ipBlacklistMonitor");
            Boolean globalEnabled = ipBlacklistMonitor.getBoolean("enabled");
            JSONArray countries = ipBlacklistMonitor.getJSONArray("countries");

            boolean hasEnabledCountry = false;
            if (countries != null) {
                for (int i = 0; i < countries.size(); i++) {
                    if (Boolean.TRUE.equals(countries.getJSONObject(i).getBoolean("enabled"))) {
                        hasEnabledCountry = true;
                        break;
                    }
                }
            }

            boolean shouldRun = (globalEnabled == Boolean.TRUE) || hasEnabledCountry;

            if (!shouldRun) {
                log.warn("{} Skipped - globalEnabled={}, hasEnabledCountry={}",
                        TITLE, globalEnabled, hasEnabledCountry);
                return;
            }

            log.warn("{} Scheduling started, analyzing previous day's visit data", TITLE);

            // Analyze previous day's data
            LocalDate targetDate = LocalDate.now().minusDays(1);
            int blockedCount = ipBlacklistMonitorByCountryService.monitorAndBlockAbnormalIps(targetDate, config);

            log.warn("{} Scheduling completed, total {} abnormal IPs processed", TITLE, blockedCount);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(
                    AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    e.getMessage(),
                    TITLE), e);
        }
    }

    /**
     * Get configuration, or create default configuration if none provided
     */
    private JSONObject getOrCreateDefaultConfig() {
        // Case 1: No config or empty config - use defaults
        log.warn("blackListMonitor config json is {} ", configJson);
        if (configJson == null || configJson.trim().isEmpty() || "00".equals(configJson.trim()) || "${}".equals(configJson.trim())) {
            log.warn("{} Using default configuration (enabled=true, global rules 15/3, MX configured)", TITLE);
            return createDefaultConfig();
        }

        // Case 2: Try to parse provided config
        try {
            JSONObject config = JSON.parseObject(configJson);
            JSONObject linkgo = config.getJSONObject("linkgo");
            if (linkgo == null) {
                log.warn("{} Invalid config structure, using defaults", TITLE);
                return createDefaultConfig();
            }

            JSONObject ipBlacklistMonitor = linkgo.getJSONObject("ipBlacklistMonitor");
            if (ipBlacklistMonitor == null) {
                log.warn("{} Invalid config structure, using defaults", TITLE);
                return createDefaultConfig();
            }

            // Apply defaults to missing parts
            applyDefaults(ipBlacklistMonitor);

            log.warn("{} Using provided configuration", TITLE);
            return config;

        } catch (Exception e) {
            log.error("{} Failed to parse configJson, using defaults", TITLE, e);
            return createDefaultConfig();
        }
    }

    /**
     * Create default configuration:
     *   - enabled=true
     *   - global rules with default thresholds
     *   - MX configured (uses global rules)
     */
    private JSONObject createDefaultConfig() {
        JSONObject config = new JSONObject();
        JSONObject linkgo = new JSONObject();
        JSONObject ipBlacklistMonitor = new JSONObject();
        JSONObject global = new JSONObject();
        JSONObject rules = new JSONObject();
        JSONArray countries = new JSONArray();
        JSONObject mxCountry = new JSONObject();

        rules.put("singleLinkDailyThreshold", DEFAULT_SINGLE_LINK_THRESHOLD);
        rules.put("distinctTargetKeyDailyThreshold", DEFAULT_DISTINCT_TARGET_THRESHOLD);
        global.put("rules", rules);

        mxCountry.put("countryCode", "MX");
        countries.add(mxCountry);

        ipBlacklistMonitor.put("enabled", DEFAULT_ENABLED);
        ipBlacklistMonitor.put("global", global);
        ipBlacklistMonitor.put("countries", countries);

        linkgo.put("ipBlacklistMonitor", ipBlacklistMonitor);
        config.put("linkgo", linkgo);

        return config;
    }

    /**
     * Apply sensible defaults to a parsed config
     */
    private void applyDefaults(JSONObject ipBlacklistMonitor) {
        // Default enabled=true if not specified
        if (!ipBlacklistMonitor.containsKey("enabled")) {
            ipBlacklistMonitor.put("enabled", DEFAULT_ENABLED);
        }

        // Ensure global rules exist
        JSONObject global = ipBlacklistMonitor.getJSONObject("global");
        if (global == null) {
            global = new JSONObject();
            ipBlacklistMonitor.put("global", global);
        }
        JSONObject rules = global.getJSONObject("rules");
        if (rules == null) {
            rules = new JSONObject();
            global.put("rules", rules);
        }
        if (!rules.containsKey("singleLinkDailyThreshold")) {
            rules.put("singleLinkDailyThreshold", DEFAULT_SINGLE_LINK_THRESHOLD);
        }
        if (!rules.containsKey("distinctTargetKeyDailyThreshold")) {
            rules.put("distinctTargetKeyDailyThreshold", DEFAULT_DISTINCT_TARGET_THRESHOLD);
        }

        // Ensure countries list exists and has MX by default
        JSONArray countries = ipBlacklistMonitor.getJSONArray("countries");
        if (countries == null || countries.isEmpty()) {
            countries = new JSONArray();
            JSONObject mxCountry = new JSONObject();
            mxCountry.put("countryCode", "MX");
            countries.add(mxCountry);
            ipBlacklistMonitor.put("countries", countries);
        }
    }
}

