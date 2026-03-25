package com.marketingkit.linkgo.infrastructure.service.location;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.google.common.annotations.VisibleForTesting;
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
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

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
    private static final String AGENT_SEGMENT_URL = "https://www.cybotstar.cn/openapi/v1/conversation/segment/create/";
    private static final String AGENT_TOKEN_SEASIDE = "MTc2MTAzNzYzMDIxMQpNc0tjUmNlTGIyajVQWVdkL2FRRjl4RVRMWnM9";
    private static final String AGENT_KEY_SEASIDE = "dnYzF9Bv0K2yeIngA3gdF4qO1EU%3D";

    private static final String AGENT_TOKEN_INNER = "MTc2MTU2NjIyNzIzOQpXbHRLa3NLdk52TEpTNmU1VlpIUFZQR29DZms9";
    private static final String AGENT_KEY_INNER = "1%2F9gZZMUm9iucWP%2BJqTiZFX2sgw%3D";

    private static final int MAX_RETRIES = 2;
    private static final int RETRY_MIN_DELAY_MS = 1000;
    private static final int RETRY_MAX_DELAY_MS = 3000;
    private static final long SEGMENT_CODE_LOCK_EXPIRE_MS = 10_000L;
    private static final int SEGMENT_CODE_WAIT_RETRY_TIMES = 20;
    private static final long SEGMENT_CODE_WAIT_INTERVAL_MS = 100L;
    private static final Random random = new Random();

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
    public GeoAttribution getAttributionFromIpByIp2Region(String apiCode, String shortCode, String ip) {
        try {
            InetAddress inetAddress = InetAddress.getByName(ip);
            Searcher searcher = inetAddress instanceof Inet4Address ? searcherIpv4 : searcherIpv6;
            if (searcher == null) {
                throw new IllegalStateException("ip2region searcher not initialized");
            }
            String result = searcher.search(ip);
            logger.warn("Ip2Region: apiCode:{}, shortCode:{}, ip:{}, result:{}", apiCode, shortCode, ip, result);
            String[] parts = result.split("\\|");
            String originalCountry = (parts.length > 0 && !Objects.equals(parts[0], "0")) ? parts[0] : "";
            String originalRegion = (parts.length > 1 && !Objects.equals(parts[1], "0")) ? parts[1] : "";
            String originalCity = (parts.length > 2 && !Objects.equals(parts[2], "0")) ? parts[2] : "";
            logger.warn("Ip2Region: apiCode:{}, shortCode:{}, ip:{}, originalCountry:{}, originalRegion:{}, originalCity:{}",
                    apiCode, shortCode, ip, originalCountry, originalRegion, originalCity);
            return buildGeoAttribution(originalCountry, originalRegion, originalCity);
        } catch (Exception e) {
            logger.error("Ip2Region query failed for apiCode:{}, shortCode:{}, ip:{}, error: {}", apiCode, shortCode, ip, e.getMessage());
            return new GeoAttribution();
        }
    }

    /**
     * implement by GeoIp
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByGeoIp(String apiCode, String shortCode, String ip) {
        try {

            InetAddress ipAddress = InetAddress.getByName(ip);
            CityResponse response = reader.city(ipAddress);
            logger.warn("GeoIp: apiCode:{}, shortCode:{}, ip:{}, result:{}", apiCode, shortCode, ip, response);
            if (response != null) {
                String originalCountry = response.getCountry().getName();
                String originalRegion = "";
                if (!response.getSubdivisions().isEmpty()) {
                    originalRegion = response.getSubdivisions().get(0).getName();
                }
                String originalCity = response.getCity().getName();
                logger.warn("GeoIp: apiCode:{}, shortCode:{}, ip:{}, originalCountry:{}, originalRegion:{}, originalCity:{}",
                        apiCode, shortCode, ip, originalCountry, originalRegion, originalCity);
                return buildGeoAttribution(originalCountry, originalRegion, originalCity);
            } else {
                return new GeoAttribution();
            }

        } catch (Exception e) {
            logger.error("GeoIp query failed for apiCode:{}, shortCode:{}, ip:{}, error: {}", apiCode, shortCode, ip, e.getMessage());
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

    private int getSecondsUntilTomorrow() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrowStart = LocalDate.now().plusDays(1).atStartOfDay();
        return (int) Math.max(1, ChronoUnit.SECONDS.between(now, tomorrowStart));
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
    public GeoAttribution getAttributionFromIpByIpInfo(String apiCode, String shortCode, String ip) {

        if (!isIpInfoQueryEnabled()) {
            logger.warn("IpInfo query is disabled due to rate limit, skipping for apiCode:{}, shortCode:{}, ip: {}", apiCode, shortCode, ip);
            return new GeoAttribution();
        }

        if ("0.0.0.0".equals(ip)) {
            logger.warn("Mock mode: simulating Rate limit exceeded for apiCode:{}, shortCode:{}, ip: {}", apiCode, shortCode, ip);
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
                    logger.warn("inner ipInfo: apiCode:{}, shortCode:{}, ip:{}, result:{}, attempt:{}",
                            apiCode, shortCode, ip, map.toString(), attempt);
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
                    logger.warn("open ipInfo: apiCode:{}, shortCode:{}, ip:{}, result:{}, attempt:{}",
                            apiCode, shortCode, ip, map.toString(), attempt);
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
                    long delay = RETRY_MIN_DELAY_MS + random.nextInt(RETRY_MAX_DELAY_MS - RETRY_MIN_DELAY_MS);
                    logger.warn("ipInfo non-success response for apiCode:{}, shortCode:{}, ip: {}, retrying after {}ms... attempt:{}",
                            apiCode, shortCode, ip, delay, attempt + 1);
                    Thread.sleep(delay);
                    continue;
                }

                if (!body.isEmpty()) {
                    String originalCountry = body.getString(LocationType.COUNTRY.getType());
                    String originalRegion = body.getString(LocationType.REGION.getType());
                    String originalCity = body.getString(LocationType.CITY.getType());
                    if (StringUtils.isBlank(originalCountry) && StringUtils.isBlank(originalRegion) && StringUtils.isBlank(originalCity)) {
                        return new GeoAttribution();
                    }
                    logger.warn("ipInfo: apiCode:{}, shortCode:{}, ip:{}, originalCountry:{}, originalRegion:{}, originalCity:{}",
                            apiCode, shortCode, ip, originalCountry, originalRegion, originalCity);
                    geoAttribution = buildGeoAttribution(originalCountry, originalRegion, originalCity);
                }

                return geoAttribution;
            } catch (Exception e) {
                if (attempt < MAX_RETRIES) {
                    long delay = RETRY_MIN_DELAY_MS + random.nextInt(RETRY_MAX_DELAY_MS - RETRY_MIN_DELAY_MS);
                    logger.warn("ipInfo query exception for apiCode:{}, shortCode:{}, ip: {}, retrying after {}ms... attempt:{}, error:{}",
                            apiCode, shortCode, ip, delay, attempt + 1, e.getMessage());
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    logger.error("IpInfo query failed after retries for apiCode:{}, shortCode:{}, ip: {}, error: {}",
                            apiCode, shortCode, ip, e.getMessage());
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
    public GeoAttribution getAttributionFromIpByLLM(String apiCode, String shortCode, String ip, String agentToken, String agentKey) {
        GeoAttribution geoAttribution = new GeoAttribution();

        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            try {
                JSONObject body = new JSONObject();
                boolean success = false;

                if (internationalConfig != null && !internationalConfig.isOpenType()) {

                    String segmentCode = getOrRefreshDailySegmentCode();
                    logger.warn("segmentCode create date:{}, segmentCode:{}", LocalDate.now(), segmentCode);

                    JSONObject json = new JSONObject();
                    json.put("cybertron-robot-token", agentToken);
                    json.put("username", llmUserName);
                    json.put("question", ip);
                    if (StringUtils.isNotBlank(segmentCode)) {
                        json.put("segment_code", segmentCode);
                    }

                    Header[] headers = new Header[]{
                            new BasicHeader("Content-Type", "application/json"),
                            new BasicHeader("cybertron-robot-key", agentKey)
                    };
                    HashMap<String, String> map = httpProxyClient.sendByCodeWithLogWithHeader(json, AGENT_URL,
                            isProxy, MediaType.APPLICATION_JSON_UTF8_VALUE, headers);
                    logger.warn("inner LLM: apiCode:{}, shortCode:{}, ip:{}, result:{}, attempt:{}", apiCode, shortCode, ip, map.toString(), attempt);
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
                    logger.warn("open LLM: apiCode:{}, shortCode:{}, ip:{}, result:{}, attempt:{}", apiCode, shortCode, ip, map.toString(), attempt);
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
                    long delay = RETRY_MIN_DELAY_MS + random.nextInt(RETRY_MAX_DELAY_MS - RETRY_MIN_DELAY_MS);
                    logger.warn("LLM non-success response for apiCode:{}, shortCode:{}, ip: {}, retrying after {}ms... attempt:{}",
                            apiCode, shortCode, ip, delay, attempt + 1);
                    Thread.sleep(delay);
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
                    logger.warn("LLM: apiCode:{}, shortCode:{}, ip:{}, originalCountry:{}, originalRegion:{}, originalCity:{}",
                            apiCode, shortCode, ip, originalCountry, originalRegion, originalCity);
                    geoAttribution = buildGeoAttribution(originalCountry, originalRegion, originalCity);
                }

                return geoAttribution;
            } catch (Exception e) {
                if (attempt < MAX_RETRIES) {
                    long delay = RETRY_MIN_DELAY_MS + random.nextInt(RETRY_MAX_DELAY_MS - RETRY_MIN_DELAY_MS);
                    logger.warn("LLM query exception for apiCode:{}, shortCode:{}, ip: {}, retrying after {}ms... attempt:{}, error:{}",
                            apiCode, shortCode, ip, delay, attempt + 1, e.getMessage());
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    logger.error("LLM query failed after retries for apiCode:{}, shortCode:{}, ip: {}, error: {}",
                            apiCode, shortCode, ip, e.getMessage());
                }
            }
        }

        return new GeoAttribution();
    }

    @Override
    public Map<String, GeoAttribution> getLocationByIps(String apiCode, String shortCode, String ip) {

        Map<String, GeoAttribution> result = new HashMap<>();
        GeoAttribution locationResult = getLocationByIpWithPriority(apiCode, shortCode, ip);
        result.put(ip, locationResult);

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

    @VisibleForTesting
    @Override
    public Map<String, Map<String, GeoAttribution>> getLocationByIpsTest(String ip, String type) {

        Map<String, Map<String, GeoAttribution>> result = new HashMap<>();
        Map<String, GeoAttribution> map = new HashMap<>();
        if ("0.0.0.0".equals(ip)) {
            map.put("IpInfo", getAttributionFromIpByIpInfo("test", "test", ip));
        } else {
            switch (type){
                case "IP2Region":
                    map.put("IP2Region", getAttributionFromIpByIp2Region("test", "test", ip));
                    break;
                case "GeoIp":
                    map.put("GeoIp", getAttributionFromIpByGeoIp("test", "test", ip));
                    break;
                case "IpInfo":
                    map.put("IpInfo", getAttributionFromIpByIpInfo("test", "test", ip));
                    break;
                case "LLM":
                    if (internationalConfig != null && !internationalConfig.isOpenType()) {
                        map.put("INNER LLM", getAttributionFromIpByLLM("test", "test", ip, AGENT_TOKEN_INNER, AGENT_KEY_INNER));
                    } else {
                        map.put("OPEN LLM", getAttributionFromIpByLLM("test", "test", ip, AGENT_TOKEN_SEASIDE, AGENT_KEY_SEASIDE));
                    }
                    break;
                case "All":
                    map.put("IP2Region", getAttributionFromIpByIp2Region("test", "test", ip));
                    map.put("GeoIp", getAttributionFromIpByGeoIp("test", "test", ip));
                    map.put("IpInfo", getAttributionFromIpByIpInfo("test", "test", ip));
                    if (internationalConfig != null && !internationalConfig.isOpenType()) {
                        map.put("INNER LLM", getAttributionFromIpByLLM("test", "test", ip, AGENT_TOKEN_INNER, AGENT_KEY_INNER));
                    } else {
                        map.put("OPEN LLM", getAttributionFromIpByLLM("test", "test", ip, AGENT_TOKEN_SEASIDE, AGENT_KEY_SEASIDE));
                    }
                    break;
                default:
                    GeoAttribution locationByIpWithPriority = getLocationByIpWithPriority("test", "test", ip);
                    map.put("finalResult", locationByIpWithPriority);
                    break;
            }
        }
        result.put(ip, map);


        return result;
    }


    /**
     * Get location for single IP with priority-based querying
     * <p>
     * Logic:
     * 1. Query each data source in priority order
     * 2. Use the first source that returns a non-empty country, taking all its fields (country, region, city) together
     * 3. No cross-priority field completion — region/city only come from the same source as country
     */
    private GeoAttribution getLocationByIpWithPriority(String apiCode, String shortCode, String ip) {
        List<Integer> priorities;
        if (internationalConfig != null && !internationalConfig.isOpenType()) {
            priorities = Arrays.asList(1, 2, 3, 4);
        } else {
            priorities = Arrays.asList(1, 2, 3);
        }

        for (Integer priority : priorities) {
            try {
                GeoAttribution locationData = executeQueryByPriority(apiCode, shortCode, ip, priority);

                if (locationData == null || locationData.getCountryName().isEmpty()) {
                    continue;
                }

                logger.warn("IP: {} - Priority {} filled country:{}, region:{}, city:{}",
                        ip, priority, locationData.getCountryName(), locationData.getRegionName(), locationData.getCityName());
                return locationData;

            } catch (Exception e) {
                logger.error("Priority {} query failed for IP: {}, error: {}", priority, ip, e.getMessage());
            }
        }

        logger.warn("IP: {} - No country found from any data source", ip);
        return new GeoAttribution();
    }

    /**
     * Execute the corresponding query method based on priority
     */
    private GeoAttribution executeQueryByPriority(String apiCode, String shortCode, String ip, Integer priority) {
        if (internationalConfig != null && !internationalConfig.isOpenType()) {
            // Internal configuration
            return switch (priority) {
                case 1 -> getAttributionFromIpByIp2Region(apiCode, shortCode, ip);
                case 2 -> getAttributionFromIpByGeoIp(apiCode, shortCode, ip);
                case 3 -> getAttributionFromIpByIpInfo(apiCode, shortCode, ip);
                case 4 -> getAttributionFromIpByLLM(apiCode, shortCode, ip, AGENT_TOKEN_INNER, AGENT_KEY_INNER);
                default -> null;
            };
        } else {
            // External configuration
            return switch (priority) {
                case 1 -> getAttributionFromIpByGeoIp(apiCode, shortCode, ip);
                case 2 -> getAttributionFromIpByIpInfo(apiCode, shortCode, ip);
                case 3 -> getAttributionFromIpByLLM(apiCode, shortCode, ip, AGENT_TOKEN_SEASIDE, AGENT_KEY_SEASIDE);
                default -> null;
            };
        }
    }

    /**
     * Returns the segmentCode valid for the current day. Fetched once per day; subsequent requests reuse the cached value.
     */
    private String getOrRefreshDailySegmentCode() {
        String cachedSegmentCode = getDailySegmentCodeFromRedis();
        if (StringUtils.isNotBlank(cachedSegmentCode)) {
            return cachedSegmentCode;
        }

        String lockRequestId = UUID.randomUUID().toString();
        boolean lockAcquired = false;
        try {
            lockAcquired = redisClient.lock(
                    RedisKeyConstant.LOCATION_LLM_SEGMENT_CODE_LOCK,
                    lockRequestId,
                    SEGMENT_CODE_LOCK_EXPIRE_MS
            );
            if (lockAcquired) {
                cachedSegmentCode = getDailySegmentCodeFromRedis();
                if (StringUtils.isNotBlank(cachedSegmentCode)) {
                    return cachedSegmentCode;
                }

                String newSegmentCode = createSegmentCode();
                if (StringUtils.isBlank(newSegmentCode)) {
                    return "";
                }

                int ttlSeconds = getSecondsUntilTomorrow();
                redisClient.setex(RedisKeyConstant.LOCATION_LLM_SEGMENT_CODE, newSegmentCode, ttlSeconds);
                logger.warn("Created new daily segmentCode and cached in redis, ttl={}s", ttlSeconds);
                return newSegmentCode;
            }
        } catch (Exception e) {
            logger.error("Failed to refresh daily segmentCode with distributed lock", e);
        } finally {
            if (lockAcquired) {
                try {
                    redisClient.unlock(RedisKeyConstant.LOCATION_LLM_SEGMENT_CODE_LOCK, lockRequestId);
                } catch (Exception e) {
                    logger.warn("Failed to release segmentCode lock, requestId={}", lockRequestId, e);
                }
            }
        }

        for (int i = 0; i < SEGMENT_CODE_WAIT_RETRY_TIMES; i++) {
            try {
                TimeUnit.MILLISECONDS.sleep(SEGMENT_CODE_WAIT_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            cachedSegmentCode = getDailySegmentCodeFromRedis();
            if (StringUtils.isNotBlank(cachedSegmentCode)) {
                return cachedSegmentCode;
            }
        }

        logger.warn("Failed to acquire segmentCode lock or wait timeout, return empty segmentCode");
        return "";
    }

    private String getDailySegmentCodeFromRedis() {
        try {
            return redisClient.get(RedisKeyConstant.LOCATION_LLM_SEGMENT_CODE);
        } catch (Exception e) {
            logger.error("Failed to read daily segmentCode from redis", e);
            return "";
        }
    }

    public String createSegmentCode() {
        try {
            com.alibaba.fastjson.JSONObject json = new com.alibaba.fastjson.JSONObject();
            json.put("username", llmUserName);

            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type", "application/json"),
                    new BasicHeader("cybertron-robot-token", AGENT_TOKEN_INNER),
                    new BasicHeader("cybertron-robot-key", AGENT_KEY_INNER),
                    new BasicHeader("username", llmUserName)
            };
            HashMap<String, String> map = httpProxyClient.sendByCodeWithLogWithHeader(
                    json, AGENT_SEGMENT_URL, isProxy, "application/json;charset=UTF-8"
                    , headers);
            String httpcode = map.get("httpcode");
            if (StringUtils.isNotBlank(httpcode) && "200".equals(httpcode)) {
                com.alibaba.fastjson.JSONObject jsonResult = JSON.parseObject(map.get("content"));
                if (ServiceResultEnum.SUCCESS.getCode().equals(jsonResult.getString("code"))) {
                    com.alibaba.fastjson.JSONObject data = jsonResult.getJSONObject("data");
                    return data.getString("segment_code");
                }
            }
            return "";
        } catch (Exception e) {
            logger.error("create segment error", e);
            return "";
        }
    }

}