package com.marketingkit.linkgo.infrastructure.service.location;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.marketingkit.common.constants.RedisKeyConstant;
import com.marketingkit.common.enums.ServiceResultEnum;
import com.marketingkit.linkgo.domain.location.dto.GeoAttribution;
import com.marketingkit.linkgo.domain.location.dto.GeoLocationInfo;
import com.marketingkit.linkgo.domain.location.dto.GeoRequestDTO;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import com.marketingkit.linkgo.domain.location.service.GeoLocationService;
import com.marketingkit.linkgo.domain.location.service.GeoLocationTranslateService;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.infrastructure.config.InternationalConfig;
import com.marketingkit.linkgo.infrastructure.service.http.HttpProxyClient;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CityResponse;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.lionsoul.ip2region.xdb.LongByteArray;
import org.lionsoul.ip2region.xdb.Searcher;
import org.lionsoul.ip2region.xdb.Version;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.*;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

/**
 * @ClassName GeoLocationTranslationServiceImpl
 * @Date 2025/10/27
 */
@Service
public class GeoLocationServiceImpl implements GeoLocationService {

    private static final Logger logger = LoggerFactory.getLogger(GeoLocationServiceImpl.class);

    @Resource
    InternationalConfig internationalConfig;

    @Resource
    GeoLocationTranslateService geoLocationTranslateService;

    @Resource
    private HttpProxyClient httpProxyClient;

    @Resource
    private RedisClient redisClient;

    @Value("${api.marketingCheck.getIpInfoDetail:/ipInfo/getIpInfoDetail}")
    private String getIpInfoDetail;

    @Value("${api.marketingCheck.getIpAgentDetail:/ipInfo/getIpAgentDetailNew}")
    private String getIpAgentDetail;

    @Value("${otherConfig.llm.user_name:00}")
    private String llmUserName;

    @Value("${otherConfig.location.db.path:/opt/data1/inloan/download/marketing/location/db}")
    private String locationDbPath;

    @Value("${otherConfig.proxy.isProxy:false}")
    private Boolean isProxy;

    @Value("${geo.location.enabled:false}")
    private Boolean geoLocationEnabled;

    //ipInfo config
    private static final String TOKEN = "2e137ebab2c1c7";
    private static final String API_URL = "https://ipinfo.io/";

    //ip2Region config
    private static final String REGION_DB_FILE_IPV4 = "ip2region_v4.xdb";
    private static final String REGION_DB_FILE_IPV6 = "ip2region_v6.xdb";
    private Searcher searcherIpv4;
    private Searcher searcherIpv6;

    //GeoIp config
    private static final String GEO_DB_FILE = "GeoLite2-City.mmdb";
    private DatabaseReader reader;

    //LLM config
    private static final String AGENT_URL = "https://www.cybotstar.cn/openapi/v1/conversation/dialog/";
    private static final String AGENT_TOKEN_SEASIDE = "MTc2MTAzNzYzMDIxMQpNc0tjUmNlTGIyajVQWVdkL2FRRjl4RVRMWnM9";
    private static final String AGENT_KEY_SEASIDE = "dnYzF9Bv0K2yeIngA3gdF4qO1EU%3D";

    private static final String AGENT_TOKEN_INNER = "MTc2MTU2NjIyNzIzOQpXbHRLa3NLdk52TEpTNmU1VlpIUFZQR29DZms9";
    private static final String AGENT_KEY_INNER = "1%2F9gZZMUm9iucWP%2BJqTiZFX2sgw%3D";

    private static final int MAX_RETRIES = 2;

    @PostConstruct
    public void initIp2RegionSearcher() {
        if (!Boolean.TRUE.equals(geoLocationEnabled)) {
            logger.warn("GeoLocation service is disabled, skipping initialization");
            return;
        }
        logger.warn("Offline database file path: {}", locationDbPath);
        try (InputStream regionV4Stream = new FileInputStream(locationDbPath + File.separator + REGION_DB_FILE_IPV4);
             InputStream regionV6Stream = new FileInputStream(locationDbPath + File.separator + REGION_DB_FILE_IPV6);
             InputStream geoIpStream = new FileInputStream(locationDbPath + File.separator + GEO_DB_FILE)) {

            byte[] dbBytesV4 = regionV4Stream.readAllBytes();
            LongByteArray longByteArrayV4 = new LongByteArray(dbBytesV4);
            searcherIpv4 = Searcher.newWithBuffer(Version.IPv4, longByteArrayV4);

            byte[] dbBytesV6 = regionV6Stream.readAllBytes();
            LongByteArray longByteArrayV6 = new LongByteArray(dbBytesV6);
            searcherIpv6 = Searcher.newWithBuffer(Version.IPv6, longByteArrayV6);

            reader = new DatabaseReader.Builder(geoIpStream).build();

        } catch (IOException e) {
            logger.error("Failed to initialize!", e);
        }
    }

    /**
     * Build GeoAttribution object with original and translated values
     *
     * @param originalCountry original country value
     * @param originalRegion  original region value
     * @param originalCity    original city value
     * @return GeoAttribution object with both original and translated values
     */
    private GeoAttribution buildGeoAttribution(String originalCountry, String originalRegion, String originalCity) {
        GeoAttribution geoAttribution = new GeoAttribution();

        // Store original values
        geoAttribution.setOriginalCountry(originalCountry);
        geoAttribution.setOriginalRegion(originalRegion);
        geoAttribution.setOriginalCity(originalCity);

        GeoLocationInfo countryInfo = null;
        GeoLocationInfo regionInfo = null;

        if (StringUtils.isNotBlank(originalCountry)) {
            countryInfo = geoLocationTranslateService.translate(originalCountry, LocationType.COUNTRY, null, null);
            if (countryInfo != null) {
                geoAttribution.setCountryInfo(countryInfo);
            }
        }
        if (StringUtils.isNotBlank(originalRegion)) {
            String countryName = countryInfo != null ? countryInfo.getLocationName() : null;
            regionInfo = geoLocationTranslateService.translate(originalRegion, LocationType.REGION, countryName, null);
            if (regionInfo != null) {
                geoAttribution.setRegionInfo(regionInfo);
            }
        }
        if (StringUtils.isNotBlank(originalCity)) {
            String countryName = countryInfo != null ? countryInfo.getLocationName() : null;
            String regionName = regionInfo != null ? regionInfo.getLocationName() : null;
            GeoLocationInfo cityInfo = geoLocationTranslateService.translate(originalCity, LocationType.CITY, countryName, regionName);
            if (cityInfo != null) {
                geoAttribution.setCityInfo(cityInfo);
            }
        }

        return geoAttribution;
    }

    /**
     * implement by Ip2Region
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByIp2Region(String ip) {
        try {
            InetAddress inetAddress = InetAddress.getByName(ip);
            Searcher searcher = inetAddress instanceof Inet4Address ? searcherIpv4 : searcherIpv6;
            if (searcher == null) {
                throw new IllegalStateException("ip2region searcher not initialized");
            }
            String result = searcher.search(ip);
            logger.warn("Ip2Region result:{}", result);
            String[] parts = result.split("\\|");
            String originalCountry = (parts.length > 0 && !Objects.equals(parts[0], "0")) ? parts[0] : "";
            String originalRegion = (parts.length > 1 && !Objects.equals(parts[1], "0")) ? parts[1] : "";
            String originalCity = (parts.length > 2 && !Objects.equals(parts[2], "0")) ? parts[2] : "";
            logger.warn("Ip2Region: {},originalCountry: {},originalRegion: {},originalCity: {}", ip, originalCountry, originalRegion, originalCity);
            return buildGeoAttribution(originalCountry, originalRegion, originalCity);
        } catch (Exception e) {
            logger.error("Ip2Region query failed for IP: {}, error: {}", ip, e.getMessage());
            return new GeoAttribution();
        }
    }

    /**
     * implement by GeoIp
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByGeoIp(String ip) {
        try {

            InetAddress ipAddress = InetAddress.getByName(ip);
            CityResponse response = reader.city(ipAddress);
            logger.warn("GeoIp result:{}", response);
            if (response != null) {
                String originalCountry = response.getCountry().getName();
                String originalRegion = "";
                if (!response.getSubdivisions().isEmpty()) {
                    originalRegion = response.getSubdivisions().get(0).getName();
                }
                String originalCity = response.getCity().getName();
                logger.warn("GeoIp: {},originalCountry: {},originalRegion: {},originalCity: {}", ip, originalCountry, originalRegion, originalCity);
                return buildGeoAttribution(originalCountry, originalRegion, originalCity);
            } else {
                // If file query returns no results, set default values
                return new GeoAttribution();
            }

        } catch (Exception e) {
            logger.error("GeoIp query failed for IP: {}, error: {}", ip, e.getMessage());
            return new GeoAttribution();
        }
    }

    private boolean isIpInfoQueryEnabled() {
        try {
            return !redisClient.exists(RedisKeyConstant.IPINFO_RATE_LIMIT_DISABLED);
        } catch (Exception e) {
            logger.error("Failed to check ipInfo query status from Redis, defaulting to enabled", e);
            return true;
        }
    }

    private void disableIpInfoQuery() {
        try {
            int ttlSeconds = getSecondsUntilNextMonth();
            redisClient.setex(RedisKeyConstant.IPINFO_RATE_LIMIT_DISABLED, "1", ttlSeconds);
            logger.warn("IpInfo query disabled due to rate limit exceeded, TTL={}s, will auto re-enable next month", ttlSeconds);
        } catch (Exception e) {
            logger.error("Failed to set ipInfo rate limit flag in Redis", e);
        }
    }

    private int getSecondsUntilNextMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfNextMonth = today.withDayOfMonth(1).plusMonths(1);
        return (int) ChronoUnit.SECONDS.between(today.atStartOfDay(), firstDayOfNextMonth.atStartOfDay());
    }

    private boolean checkAndHandleIpInfoRateLimit(String content) {
        if (content != null && content.contains("Rate limit exceeded")) {
            disableIpInfoQuery();
            return true;
        }
        return false;
    }

    /**
     * implement by ipInfo
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByIpInfo(String ip) {

        if (!isIpInfoQueryEnabled()) {
            logger.warn("IpInfo query is disabled due to rate limit, skipping for IP: {}", ip);
            return new GeoAttribution();
        }

        if ("0.0.0.0".equals(ip)) {
            logger.warn("Mock mode: simulating Rate limit exceeded for IP: {}", ip);
            checkAndHandleIpInfoRateLimit("Rate limit exceeded");
            return new GeoAttribution();
        }

        GeoAttribution geoAttribution = new GeoAttribution();
        String url = API_URL + ip + "/json?token=" + TOKEN;

        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            try {
                JSONObject body = new JSONObject();
                boolean success = false;

                if (internationalConfig != null && !internationalConfig.isOpenType()) {
                    HashMap<String, String> map = httpProxyClient.get(url, isProxy, null);
                    logger.warn("inner ipInfo result:{}, attempt:{}", map.toString(), attempt);
                    if (checkAndHandleIpInfoRateLimit(map.get("content"))) {
                        return new GeoAttribution();
                    }
                    if ("200".equals(map.get("httpcode"))) {
                        String content = map.get("content");
                        body = JSONObject.parseObject(content);
                        success = true;
                    }
                } else {
                    GeoRequestDTO geoRequestDTO = new GeoRequestDTO();
                    geoRequestDTO.setIp(ip);
                    HashMap<String, String> map = httpProxyClient.sendByCode(geoRequestDTO, getIpInfoDetail,
                            false, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
                    logger.warn("open ipInfo result:{}, attempt:{}", map.toString(), attempt);
                    if (checkAndHandleIpInfoRateLimit(map.get("content"))) {
                        return new GeoAttribution();
                    }
                    if ("200".equals(map.get("httpcode"))) {
                        String content = map.get("content");
                        JSONObject jsonObject = JSONObject.parseObject(content);
                        if (ServiceResultEnum.SUCCESS.getCode().equals(jsonObject.getString("code"))) {
                            body = jsonObject.getJSONObject("data");
                            success = true;
                        }
                    }
                }

                if (!success && attempt < MAX_RETRIES) {
                    logger.warn("ipInfo non-success response for IP: {}, retrying... attempt:{}", ip, attempt + 1);
                    continue;
                }

                if (!body.isEmpty()) {
                    String originalCountry = body.getString(LocationType.COUNTRY.getType());
                    String originalRegion = body.getString(LocationType.REGION.getType());
                    String originalCity = body.getString(LocationType.CITY.getType());
                    if (StringUtils.isBlank(originalCountry) && StringUtils.isBlank(originalRegion) && StringUtils.isBlank(originalCity)) {
                        return new GeoAttribution();
                    }
                    logger.warn("ipInfo: {},originalCountry: {},originalRegion: {},originalCity: {}",
                            ip, originalCountry, originalRegion, originalCity);
                    geoAttribution = buildGeoAttribution(originalCountry, originalRegion, originalCity);
                }

                return geoAttribution;
            } catch (Exception e) {
                if (attempt < MAX_RETRIES) {
                    logger.warn("ipInfo query exception for IP: {}, retrying... attempt:{}, error:{}", ip, attempt + 1, e.getMessage());
                } else {
                    logger.error("IpInfo query failed after retries for IP: {}, error: {}", ip, e.getMessage());
                }
            }
        }

        return new GeoAttribution();
    }

    /**
     * Parse the "data" field from LLM response, handling both JSONObject and String types.
     */
    private JSONObject parseLlmDataField(JSONObject jsonObject) {
        Object data = jsonObject.get("data");
        if (data instanceof JSONObject) {
            return (JSONObject) data;
        }
        if (data instanceof String) {
            return JSONObject.parseObject((String) data);
        }
        return null;
    }

    /**
     * Parse the "answer" field from LLM data, handling JSONObject, JSONArray, and String types.
     */
    private JSONObject parseLlmAnswerField(JSONObject body) {
        Object answer = body.get("answer");
        if (answer instanceof JSONObject) {
            return (JSONObject) answer;
        }
        if (answer instanceof JSONArray jsonArray) {
            return jsonArray.isEmpty() ? null : jsonArray.getJSONObject(0);
        }
        if (answer instanceof String answerStr) {
            String trimmed = answerStr.trim();
            if (trimmed.startsWith("[")) {
                JSONArray jsonArray = JSONArray.parseArray(trimmed);
                return jsonArray.isEmpty() ? null : jsonArray.getJSONObject(0);
            }
            return JSONObject.parseObject(trimmed);
        }
        return null;
    }

    /**
     * implement by LLM
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByLLM(String ip, String agentToken, String agentKey) {
        GeoAttribution geoAttribution = new GeoAttribution();

        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            try {
                JSONObject body = new JSONObject();
                boolean success = false;

                if (internationalConfig != null && !internationalConfig.isOpenType()) {
                    JSONObject json = new JSONObject();
                    json.put("cybertron-robot-token", agentToken);
                    json.put("username", llmUserName);
                    json.put("question", ip);

                    Header[] headers = new Header[]{
                            new BasicHeader("Content-Type", "application/json"),
                            new BasicHeader("cybertron-robot-key", agentKey)
                    };
                    HashMap<String, String> map = httpProxyClient.sendByCodeWithLogWithHeader(json, AGENT_URL,
                            isProxy, MediaType.APPLICATION_JSON_UTF8_VALUE, headers);
                    logger.warn("inner LLM result:{}, attempt:{}", map.toString(), attempt);
                    if ("200".equals(map.get("httpcode"))) {
                        JSONObject jsonObject = JSONObject.parseObject(map.get("content"));
                        if (ServiceResultEnum.SUCCESS.getCode().equals(jsonObject.getString("code"))) {
                            body = parseLlmDataField(jsonObject);
                            success = true;
                        }
                    }
                } else {
                    GeoRequestDTO geoRequestDTO = new GeoRequestDTO();
                    geoRequestDTO.setIp(ip);
                    HashMap<String, String> map = httpProxyClient.sendByCode(geoRequestDTO, getIpAgentDetail,
                            false, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
                    logger.warn("open LLM result:{}, attempt:{}", map.toString(), attempt);
                    if ("200".equals(map.get("httpcode"))) {
                        String content = map.get("content");
                        JSONObject jsonObject = JSONObject.parseObject(content);
                        if (ServiceResultEnum.SUCCESS.getCode().equals(jsonObject.getString("code"))) {
                            body = parseLlmDataField(jsonObject);
                            success = true;
                        }
                    }
                }

                if (!success && attempt < MAX_RETRIES) {
                    logger.warn("LLM non-success response for IP: {}, retrying... attempt:{}", ip, attempt + 1);
                    continue;
                }

                if (body != null && !body.isEmpty()) {
                    JSONObject answer = parseLlmAnswerField(body);
                    if (answer == null) {
                        return new GeoAttribution();
                    }
                    String originalCountry = answer.getString(LocationType.COUNTRY.getType());
                    String originalRegion = answer.getString(LocationType.REGION.getType());
                    String originalCity = answer.getString(LocationType.CITY.getType());
                    logger.warn("LLM: {},originalCountry: {},originalRegion: {},originalCity: {}",
                            ip, originalCountry, originalRegion, originalCity);
                    geoAttribution = buildGeoAttribution(originalCountry, originalRegion, originalCity);
                }

                return geoAttribution;
            } catch (Exception e) {
                if (attempt < MAX_RETRIES) {
                    logger.warn("LLM query exception for IP: {}, retrying... attempt:{}, error:{}", ip, attempt + 1, e.getMessage());
                } else {
                    logger.error("LLM query failed after retries for IP: {}, error: {}", ip, e.getMessage());
                }
            }
        }

        return new GeoAttribution();
    }

    @Override
    public Map<String, GeoAttribution> getLocationByIps(List<String> ips) {

        Map<String, GeoAttribution> result = new HashMap<>();
        for (String ip : ips) {
            GeoAttribution locationResult = getLocationByIpWithPriority(ip);
            result.put(ip, locationResult);
        }

        return result;
    }

    @Override
    public Map<String, Object> getIpInfoQueryStatus() {
        Map<String, Object> status = new HashMap<>();
        boolean enabled = isIpInfoQueryEnabled();
        status.put("ipInfoQueryEnabled", enabled);
        status.put("redisKey", RedisKeyConstant.IPINFO_RATE_LIMIT_DISABLED);
        if (!enabled) {
            status.put("disabledValue", redisClient.get(RedisKeyConstant.IPINFO_RATE_LIMIT_DISABLED));
        }
        return status;
    }

    @Override
    public void setIpInfoQueryEnabled(boolean enabled) {
        if (enabled) {
            redisClient.del(RedisKeyConstant.IPINFO_RATE_LIMIT_DISABLED);
            logger.warn("IpInfo query manually enabled, Redis key deleted");
        } else {
            disableIpInfoQuery();
            logger.warn("IpInfo query manually disabled");
        }
    }

    @Override
    public Map<String, Map<String, GeoAttribution>> getLocationByIpsTest(List<String> ips) {

        Map<String, Map<String, GeoAttribution>> result = new HashMap<>();
        for (String ip : ips) {
            Map<String, GeoAttribution> map = new HashMap<>();
            if ("0.0.0.0".equals(ip)){
                map.put("IpInfo", getAttributionFromIpByIpInfo(ip));
            }else {
                map.put("IP2Region", getAttributionFromIpByIp2Region(ip));
                map.put("GeoIp", getAttributionFromIpByGeoIp(ip));
                map.put("IpInfo", getAttributionFromIpByIpInfo(ip));
                if (internationalConfig != null && !internationalConfig.isOpenType()) {
                    map.put("INNER LLM", getAttributionFromIpByLLM(ip, AGENT_TOKEN_INNER, AGENT_KEY_INNER));
                } else {
                    map.put("OPEN LLM", getAttributionFromIpByLLM(ip, AGENT_TOKEN_SEASIDE, AGENT_KEY_SEASIDE));
                }
                GeoAttribution locationByIpWithPriority = getLocationByIpWithPriority(ip);
                map.put("finalResult", locationByIpWithPriority);
            }
            result.put(ip, map);
        }

        return result;
    }


    /**
     * Get location for single IP with priority-based querying and intelligent field completion
     * <p>
     * Logic:
     * 1. Query each data source in priority order
     * 2. If the first priority has all complete fields, return directly
     * 3. If there are empty fields, continue to query the next priority
     * 4. For each field (country -> region -> city), fill according to the following rules:
     * - Check if the previous field matches (e.g., check if region matches when filling city, check if country matches when filling region)
     * - If the previous field matches, use the current priority value to fill the empty field
     * 5. Repeat until all fields are filled or all data sources have been queried
     */
    private GeoAttribution getLocationByIpWithPriority(String ip) {
        // Define priority order
        List<Integer> priorities;
        if (internationalConfig != null && !internationalConfig.isOpenType()) {
            // Internal configuration: Ip2Region -> GeoIp -> IpInfo -> LLM
            priorities = Arrays.asList(1, 2, 3, 4);
        } else {
            // External configuration: GeoIp -> IpInfo -> LLM
            priorities = Arrays.asList(1, 2, 3);
        }

        // Initialize result object
        GeoAttribution result = new GeoAttribution();

        // Query each priority in order
        for (Integer priority : priorities) {
            try {
                // Execute query method based on priority
                GeoAttribution locationData = executeQueryByPriority(ip, priority);

                if (locationData == null) {
                    continue;
                }

                // Fill country field (highest priority)
                if (result.getCountryName().isEmpty() && !locationData.getCountryName().isEmpty()) {
                    result.setCountryInfo(locationData.getCountryInfo());
                    result.setOriginalCountry(locationData.getOriginalCountry());
                    logger.warn("IP: {} - Priority {} filled country: {}", ip, priority, locationData.getCountryInfo());
                }

                // Fill region field (requires country match)
                if (result.getRegionName().isEmpty() && !result.getCountryName().isEmpty() && !locationData.getRegionName().isEmpty() &&
                            !locationData.getCountryName().isEmpty() &&
                            result.getCountryName().equals(locationData.getCountryName())) {
                        result.setRegionInfo(locationData.getRegionInfo());
                        result.setOriginalRegion(locationData.getOriginalRegion());
                        logger.warn("IP: {} - Priority {} filled region: {}", ip, priority, locationData.getRegionInfo());
                    }


                // Fill city field (requires both country and region match)
                if (canFillCityField(result, locationData)) {
                    result.setCityInfo(locationData.getCityInfo());
                    result.setOriginalCity(locationData.getOriginalCity());
                    logger.warn("IP: {} - Priority {} filled city: {}", ip, priority, locationData.getCityInfo());
                }


                // Early return if all fields are filled
                if (isLocationComplete(result)) {
                    logger.warn("IP: {} - All fields completed at priority {}", ip, priority);
                    return result;
                }

            } catch (Exception e) {
                logger.error("Priority {} query failed for IP: {}, error: {}", priority, ip, e.getMessage());
                // Continue to next priority
            }
        }

        logger.warn("IP: {} - Final result: country={}, region={}, city={}, countryCode={}",
                ip,
                result.getCountryName(),
                result.getRegionName(),
                result.getCityName(),
                result.getCountryCode());
        return result;
    }

    /**
     * Execute the corresponding query method based on priority
     */
    private GeoAttribution executeQueryByPriority(String ip, Integer priority) {
        if (internationalConfig != null && !internationalConfig.isOpenType()) {
            // Internal configuration
            return switch (priority) {
                case 1 -> getAttributionFromIpByIp2Region(ip);
                case 2 -> getAttributionFromIpByGeoIp(ip);
                case 3 -> getAttributionFromIpByIpInfo(ip);
                case 4 -> getAttributionFromIpByLLM(ip, AGENT_TOKEN_INNER, AGENT_KEY_INNER);
                default -> null;
            };
        } else {
            // External configuration
            return switch (priority) {
                case 1 -> getAttributionFromIpByGeoIp(ip);
                case 2 -> getAttributionFromIpByIpInfo(ip);
                case 3 -> getAttributionFromIpByLLM(ip, AGENT_TOKEN_SEASIDE, AGENT_KEY_SEASIDE);
                default -> null;
            };
        }
    }

    /**
     * Check if location data has complete information (country, region, city all have values)
     */
    private boolean isLocationComplete(GeoAttribution locationData) {
        if (locationData == null) {
            return false;
        }

        return !locationData.getCountryName().isEmpty() &&
                !locationData.getRegionName().isEmpty() &&
                !locationData.getCityName().isEmpty();
    }

    /**
     * Check if city field can be filled from locationData
     * Conditions:
     * 1. Result's city is empty
     * 2. Result has both country and region
     * 3. LocationData has city, country, and region
     * 4. Country and region match between result and locationData
     */
    private boolean canFillCityField(GeoAttribution result, GeoAttribution locationData) {
        // Result's city must be empty
        if (!result.getCityName().isEmpty()) {
            return false;
        }

        // Result must have both country and region
        if (result.getCountryName().isEmpty() || result.getRegionName().isEmpty()) {
            return false;
        }

        // LocationData must have city, country, and region
        if (locationData.getCityName().isEmpty() ||
                locationData.getCountryName().isEmpty() ||
                locationData.getRegionName().isEmpty()) {
            return false;
        }

        // Country and region must match
        return result.getCountryName().equals(locationData.getCountryName()) &&
                result.getRegionName().equals(locationData.getRegionName());
    }
}