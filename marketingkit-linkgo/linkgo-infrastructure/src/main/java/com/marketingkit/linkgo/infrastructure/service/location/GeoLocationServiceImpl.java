package com.marketingkit.linkgo.infrastructure.service.location;

import com.alibaba.fastjson2.JSONObject;
import com.marketingkit.linkgo.domain.location.dto.GeoAttribution;
import com.marketingkit.linkgo.domain.location.dto.GeoLiteCityLocation;
import com.marketingkit.linkgo.domain.location.dto.GeoRequestDTO;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import com.marketingkit.linkgo.domain.location.service.GeoLocationDBService;
import com.marketingkit.linkgo.domain.location.service.GeoLocationService;
import com.marketingkit.linkgo.infrastructure.config.InternationalConfig;
import com.marketingkit.linkgo.infrastructure.db.mapper.GeoTranslationPairsMapper;
import com.marketingkit.linkgo.infrastructure.service.http.HttpProxyClient;
import com.squareup.okhttp.OkHttpClient;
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

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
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
    GeoLocationDBService geoLocationDBService;

    @Resource
    private GeoTranslationPairsMapper geoTranslationPairsMapper;

    @Resource
    private HttpProxyClient httpProxyClient;

    @Value("${api.marketingCheck.getIpInfoDetail:/ipInfo/getIpInfoDetail}")
    private String getIpInfoDetail;

    @Value("${api.marketingCheck.getIpAgentDetail:/ipInfo/getIpAgentDetail}")
    private String getIpAgentDetail;

    @Value("${otherConfig.llm.user_name:00}")
    private String llmUserName;

    //inInfo config
    private static final String TOKEN = "2e137ebab2c1c7";
    private static final String API_URL = "https://ipinfo.io/";
    private static final OkHttpClient client = new OkHttpClient();

    //ip2Region config
    private static final String REGION_DB_PATH = "/geolocation/ip2region_v4.xdb";
    private static final Version VERSION = Version.IPv4;
    private static final Searcher searcher;

    //LLM config
    private static final String AGENT_URL = "https://www.cybotstar.cn/openapi/v1/conversation/dialog/";
    private static final String AGENT_TOKEN_SEASIDE = "MTc2MTAzNzYzMDIxMQpNc0tjUmNlTGIyajVQWVdkL2FRRjl4RVRMWnM9";
    private static final String AGENT_KEY_SEASIDE = "dnYzF9Bv0K2yeIngA3gdF4qO1EU%3D";

    private static final String AGENT_TOKEN_INNER = "MTc2MTU2NjIyNzIzOQpXbHRLa3NLdk52TEpTNmU1VlpIUFZQR29DZms9";
    private static final String AGENT_KEY_INNER = "1%2F9gZZMUm9iucWP%2BJqTiZFX2sgw%3D";

    static {
        try (InputStream in = GeoLocationServiceImpl.class.getResourceAsStream(REGION_DB_PATH)) {

            if (in == null) {
                throw new RuntimeException("ip2region xdb not found in classpath: " + REGION_DB_PATH);
            }
            byte[] dbBytes = in.readAllBytes();
            LongByteArray longByteArray = new LongByteArray(dbBytes);
            searcher = Searcher.newWithBuffer(VERSION, longByteArray);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Check if the given string is a country code format (2-3 uppercase letters)
     *
     * @param str string to check
     * @return true if it looks like a country code, false otherwise
     */
    private boolean isCountryCodeFormat(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        String trimmed = str.trim();
        // Country codes are typically 2-3 uppercase letters (ISO 3166-1 alpha-2 or alpha-3)
        return trimmed.length() >= 2 && trimmed.length() <= 3 && trimmed.matches("^[A-Z]+$");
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

        // Store translated values
        String translatedCountry = geoLocationDBService.translate(LocationType.COUNTRY, originalCountry);
        geoAttribution.setCountry(translatedCountry);
        geoAttribution.setRegion(geoLocationDBService.translate(LocationType.REGION, originalRegion));
        geoAttribution.setCity(geoLocationDBService.translate(LocationType.CITY, originalCity));

        // Set countryCode: if originalCountry is a country code format, use it directly; otherwise, translate from Chinese name
        if (isCountryCodeFormat(originalCountry)) {
            geoAttribution.setCountryCode(originalCountry.trim().toUpperCase());
        } else if (StringUtils.isNotBlank(translatedCountry)) {
            // Try to get country code from translated Chinese name
            String countryCode = getCountryCodeByChineseName(LocationType.COUNTRY.getCode(), translatedCountry);
            geoAttribution.setCountryCode(StringUtils.isNotBlank(countryCode) ? countryCode : "");
        } else {
            geoAttribution.setCountryCode("");
        }

        return geoAttribution;
    }

    /**
     * Build an empty GeoAttribution object with all fields set to empty string
     *
     * @return empty GeoAttribution object
     */
    private static GeoAttribution buildEmptyGeoAttribution() {
        GeoAttribution geoAttribution = new GeoAttribution();
        geoAttribution.setOriginalCountry("");
        geoAttribution.setOriginalRegion("");
        geoAttribution.setOriginalCity("");
        geoAttribution.setCountryCode("");
        geoAttribution.setCountry("");
        geoAttribution.setRegion("");
        geoAttribution.setCity("");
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
            return buildEmptyGeoAttribution();
        }
    }

    /**
     * implement by GeoIp (Database version)
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByGeoIp(String ip) {
        try {
            // Use database query instead of file reading
            GeoLiteCityLocation location = geoLocationDBService.getLocationByIp(ip);
            logger.warn("GeoIp result:{}", location.toString());
            if (location != null) {
                // Use geographic location information from database
                String originalCountry = location.getCountryName();
                String originalRegion = location.getSubdivision1Name();  // Use first-level administrative division as region
                String originalCity = location.getCityName();
                logger.warn("GeoIp: {},originalCountry: {},originalRegion: {},originalCity: {}", ip, originalCountry, originalRegion, originalCity);
                return buildGeoAttribution(originalCountry, originalRegion, originalCity);
            } else {
                // If database query returns no results, set default values
                return buildEmptyGeoAttribution();
            }
        } catch (Exception e) {
            logger.error("GeoIp query failed for IP: {}, error: {}", ip, e.getMessage());
            return buildEmptyGeoAttribution();
        }
    }

    /**
     * implement by ipInfo
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByIpInfo(String ip) {
        GeoAttribution geoAttribution = new GeoAttribution();
        String url = API_URL + ip + "/json?token=" + TOKEN;
        try {
            JSONObject body = new JSONObject();
            if (internationalConfig != null && !internationalConfig.isOpenType()) {
                HashMap<String, String> map = httpProxyClient.get(url, true, null);
                logger.warn("inner ipInfo result:{}", map.toString());
                if ("200".equals(map.get("httpcode"))) {
                    String content = map.get("content");
                    body = JSONObject.parseObject(content);
                }
            } else {
                GeoRequestDTO geoRequestDTO = new GeoRequestDTO();
                geoRequestDTO.setIp(ip);
                HashMap<String, String> map = httpProxyClient.sendByCode(geoRequestDTO, getIpInfoDetail, false, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
                logger.warn("open ipInfo result:{}", map.toString());
                if ("000000".equals(map.get("code"))) {
                    String content = map.get("data");
                    body = JSONObject.parseObject(content);
                }
            }
            if (!body.isEmpty()) {
                String originalCountry = body.getString(LocationType.COUNTRY.getType());
                String originalRegion = body.getString(LocationType.REGION.getType());
                String originalCity = body.getString(LocationType.CITY.getType());
                if (StringUtils.isBlank(originalCountry) && StringUtils.isBlank(originalRegion) && StringUtils.isBlank(originalCity)) {
                    return buildEmptyGeoAttribution();
                }
                logger.warn("ipInfo: {},originalCountry: {},originalRegion: {},originalCity: {}", ip, originalCountry, originalRegion, originalCity);
                geoAttribution = buildGeoAttribution(originalCountry, originalRegion, originalCity);
            }
            return geoAttribution;
        } catch (Exception e) {
            logger.error("IpInfo query failed for IP: {}, error: {}", ip, e.getMessage());
            return buildEmptyGeoAttribution();
        }
    }

    /**
     * implement by LLM
     *
     * @param ip single ip address
     * @return location info
     */
    public GeoAttribution getAttributionFromIpByLLM(String ip, String agentToken, String agentKey) {
        GeoAttribution geoAttribution = new GeoAttribution();
        try {

            JSONObject body = new JSONObject();
            if (internationalConfig != null && !internationalConfig.isOpenType()) {
                JSONObject json = new JSONObject();
                json.put("cybertron-robot-token", agentToken);
                json.put("username", llmUserName);
                json.put("question", ip);

                Header[] headers = new Header[]{
                        new BasicHeader("Content-Type", "application/json"),
                        new BasicHeader("cybertron-robot-key", agentKey)
                };
                HashMap<String, String> map = httpProxyClient.sendByCodeWithLogWithHeader(json, AGENT_URL, true, MediaType.APPLICATION_JSON_UTF8_VALUE, headers);
                logger.warn("inner LLM result:{}", map.toString());
                if ("200".equals(map.get("httpcode"))) {
                    String content = map.get("content");
                    body = JSONObject.parseObject(content);
                }
            } else {
                GeoRequestDTO geoRequestDTO = new GeoRequestDTO();
                geoRequestDTO.setIp(ip);
                HashMap<String, String> map = httpProxyClient.sendByCode(geoRequestDTO, getIpAgentDetail, false, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
                logger.warn("open LLM result:{}", map.toString());
                if ("200".equals(map.get("code"))) {
                    String message = map.get("message");
                    body = JSONObject.parseObject(message);
                }
            }
            if ("000000".equals(body.get("code"))) {
                JSONObject data = (JSONObject) body.get("data");
                JSONObject answer = JSONObject.parseObject(data.get("answer").toString());
                String originalCountry = answer.getString(LocationType.COUNTRY.getType());
                String originalRegion = answer.getString(LocationType.REGION.getType());
                String originalCity = answer.getString(LocationType.CITY.getType());
                logger.warn("LLM: {},originalCountry: {},originalRegion: {},originalCity: {}", ip, originalCountry, originalRegion, originalCity);
                geoAttribution = buildGeoAttribution(originalCountry, originalRegion, originalCity);
            }
            return geoAttribution;
        } catch (Exception e) {
            logger.error("LLM query failed for IP: {}, error: {}", ip, e.getMessage());
            return buildEmptyGeoAttribution();
        }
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
    public String getCountryCodeByChineseName(Integer locationType, String chineseName) {
        try {
            String locationCode = geoTranslationPairsMapper.getCountryCodeByChineseName(locationType, chineseName);
            if (locationCode != null) {
                return locationCode;
            } else {
                return "";
            }
        } catch (Exception e) {
            return "";
        }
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
        GeoAttribution result = buildEmptyGeoAttribution();

        // Query each priority in order
        for (Integer priority : priorities) {
            try {
                // Execute query method based on priority
                GeoAttribution locationData = executeQueryByPriority(ip, priority);

                if (locationData == null) {
                    continue;
                }

                // Fill country field (highest priority)
                if (StringUtils.isBlank(result.getCountry())) {
                    if (!StringUtils.isBlank(locationData.getCountry())) {
                        result.setCountry(locationData.getCountry());
                        result.setOriginalCountry(locationData.getOriginalCountry());
                        // Also fill countryCode if available
                        if (StringUtils.isNotBlank(locationData.getCountryCode())) {
                            result.setCountryCode(locationData.getCountryCode());
                        } else if (StringUtils.isNotBlank(locationData.getOriginalCountry()) && isCountryCodeFormat(locationData.getOriginalCountry())) {
                            // If originalCountry is a country code format, use it directly
                            result.setCountryCode(locationData.getOriginalCountry().trim().toUpperCase());
                        } else if (StringUtils.isNotBlank(locationData.getCountry())) {
                            // Try to get country code from translated Chinese name
                            String countryCode = getCountryCodeByChineseName(LocationType.COUNTRY.getCode(), locationData.getCountry());
                            if (StringUtils.isNotBlank(countryCode)) {
                                result.setCountryCode(countryCode);
                            }
                        }
                        logger.warn("IP: {} - Priority {} filled country: {}", ip, priority, locationData.getCountry());
                    }
                }

                // Fill region field (requires country match)
                if (StringUtils.isBlank(result.getRegion()) && !StringUtils.isBlank(result.getCountry())) {
                    if (!StringUtils.isBlank(locationData.getRegion()) &&
                            result.getCountry().equals(locationData.getCountry())) {
                        result.setRegion(locationData.getRegion());
                        result.setOriginalRegion(locationData.getOriginalRegion());
                        logger.warn("IP: {} - Priority {} filled region: {}", ip, priority, locationData.getRegion());
                    }
                }

                // Fill city field (requires both country and region match)
                if (StringUtils.isBlank(result.getCity()) && !StringUtils.isBlank(result.getCountry()) && !StringUtils.isBlank(result.getRegion())) {
                    if (!StringUtils.isBlank(locationData.getCity()) &&
                            result.getCountry().equals(locationData.getCountry()) &&
                            result.getRegion().equals(locationData.getRegion())) {
                        result.setCity(locationData.getCity());
                        result.setOriginalCity(locationData.getOriginalCity());
                        logger.warn("IP: {} - Priority {} filled city: {}", ip, priority, locationData.getCity());
                    }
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

        // Ensure countryCode is filled if country is available but countryCode is empty
        if (StringUtils.isNotBlank(result.getCountry()) && StringUtils.isBlank(result.getCountryCode())) {
            // Try to get country code from translated Chinese name
            String countryCode = getCountryCodeByChineseName(LocationType.COUNTRY.getCode(), result.getCountry());
            if (StringUtils.isNotBlank(countryCode)) {
                result.setCountryCode(countryCode);
            }
        }

        logger.warn("IP: {} - Final result: country={}, region={}, city={}, countryCode={}",
                ip, result.getCountry(), result.getRegion(), result.getCity(), result.getCountryCode());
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

        String country = locationData.getCountry();
        String region = locationData.getRegion();
        String city = locationData.getCity();

        return StringUtils.isNotBlank(country) &&
                StringUtils.isNotBlank(region) &&
                StringUtils.isNotBlank(city);
    }
}