package com.marketingkit.linkgo.infrastructure.service.location;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.marketingkit.common.constants.RedisKeyConstant;
import com.marketingkit.linkgo.domain.location.dto.GeoLocationInfo;
import com.marketingkit.linkgo.domain.location.dto.GeoNamesRequestDTO;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import com.marketingkit.linkgo.domain.location.service.GeoLocationTranslateService;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.infrastructure.config.InternationalConfig;
import com.marketingkit.linkgo.infrastructure.db.mapper.GeoLocationInfoMapper;
import com.marketingkit.linkgo.infrastructure.service.http.HttpProxyClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Geo location translation service implementation.
 * Provides geo location name standardization and translation, supporting country, region, and city types.
 *
 * @author GeoLocationTranslateServiceImpl
 * @since 2025/12/24
 */
@Slf4j
@Service
public class GeoLocationTranslateServiceImpl implements GeoLocationTranslateService {

    @Resource
    private RedisClient redisClient;

    @Resource
    private HttpProxyClient httpProxyClient;

    @Resource
    InternationalConfig internationalConfig;

    @Resource
    private GeoLocationInfoMapper geoLocationInfoMapper;

    private static final String GEONAMES_API_BASE_URL = "http://api.geonames.org/searchJSON";
    private static final int MAX_SEARCH_ROWS = 3;
    private static final int CACHE_TTL_SECONDS = 24 * 60 * 60;

    /**
     * Feature type scoring weights
     */
    private static final double FEATURE_EXACT_MATCH_SCORE = 10.0;
    private static final double FEATURE_CLASS_MATCH_SCORE = 5.0;
    private static final double CONTEXT_MATCH_SCORE = 5.0;
    private static final double NAME_EXACT_MATCH_SCORE = 5.0;
    private static final double POPULATION_WEIGHT = 0.5;

    @Value("${otherConfig.geoNames.user_name:00}")
    private String geoUsername;

    @Value("${otherConfig.proxy.isProxy:false}")
    private Boolean isProxy;

    @Value("${api.marketingCheck.getGeoNamesDetail:/ipInfo/getGeoNamesDetail}")
    private String getGeoNamesDetail;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GeoLocationInfo translate(String location, LocationType locationType, String country, String region) {
        if (StringUtils.isBlank(location)) {
            return new GeoLocationInfo();
        }

        String normalizedLocation = location.trim();
        String cacheKey = buildCacheKey(locationType, normalizedLocation);

        // 1. Try to get from cache
        GeoLocationInfo cachedInfo = getFromCache(cacheKey);
        if (cachedInfo != null) {
            return cachedInfo;
        }

        // 2. Try to get from database
        GeoLocationInfo dbInfo = getFromDatabase(location, locationType);
        if (dbInfo != null) {
            cacheResult(cacheKey, dbInfo);
            return dbInfo;
        }

        // 3. Fetch from external API
        GeoLocationInfo apiInfo = fetchFromGeonamesApi(normalizedLocation, locationType, country, region);
        // Only persist and cache if all properties are not empty
        if (isGeoLocationInfoComplete(apiInfo)) {
            // Insert into database
            geoLocationInfoMapper.insertGeoLocationInfo(apiInfo);
            // Cache result
            cacheResult(cacheKey, apiInfo);
        }
        return apiInfo;
    }

    /**
     * Build cache key
     */
    private String buildCacheKey(LocationType locationType, String normalizedLocation) {
        return String.join(":",
                RedisKeyConstant.LOCATION_TRANSFER_RULE,
                String.valueOf(locationType.getCode()),
                normalizedLocation.toLowerCase().replace(" ", "_"));
    }

    /**
     * Get geo location info from cache
     */
    private GeoLocationInfo getFromCache(String cacheKey) {
        String cachedValue = redisClient.get(cacheKey);
        if (StringUtils.isNotBlank(cachedValue)) {
            redisClient.expire(cacheKey, CACHE_TTL_SECONDS);
            return JSON.parseObject(cachedValue, GeoLocationInfo.class);
        }
        return null;
    }

    /**
     * Get geo location info from database
     */
    private GeoLocationInfo getFromDatabase(String location, LocationType locationType) {
        List<GeoLocationInfo> geoLocationInfoList = geoLocationInfoMapper.searchByKeyNameAndType(
                location, locationType.getCode());

        if (!CollectionUtils.isEmpty(geoLocationInfoList)) {
            return geoLocationInfoList.get(0);
        }
        return null;
    }

    /**
     * Fetch geo location info from external GeoNames API
     */
    private GeoLocationInfo fetchFromGeonamesApi(String normalizedLocation, LocationType locationType,
                                                 String country, String region) {
        String searchUrl = buildSearchUrl(normalizedLocation, locationType);
        JSONObject data = new JSONObject();
        if (internationalConfig != null && !internationalConfig.isOpenType()) {
            Map<String, String> resultMap = httpProxyClient.get(searchUrl, isProxy, null);
            log.warn("inner geonames result: {}", JSON.toJSONString(resultMap));
            if ("200".equals(resultMap.get("httpcode"))) {
                String content = resultMap.get("content");
                data = JSON.parseObject(content);
            }
        } else {
            GeoNamesRequestDTO params = new GeoNamesRequestDTO();
            params.setUrl(searchUrl);
            HashMap<String, String> map = httpProxyClient.sendByCode(params, getGeoNamesDetail, false, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
            log.warn("open geonames result: {}", JSON.toJSONString(map));
            if ("200".equals(map.get("httpcode"))){
                String content = map.get("content");
                JSONObject jsonObject = JSON.parseObject(content);
                if ("000000".equals(jsonObject.get("code"))){
                    data = jsonObject.getJSONObject("data");
                }
            }
        }

        if (data.isEmpty()) {
            log.warn("GeoNames API returned empty result, location={}, type={}", normalizedLocation, locationType);
            return new GeoLocationInfo(locationType.getCode(), normalizedLocation);
        }

        return parseResult(data, normalizedLocation, locationType, country, region);
    }

    /**
     * Check if all properties of GeoLocationInfo are not empty
     */
    private boolean isGeoLocationInfoComplete(GeoLocationInfo geoLocationInfo) {
        return geoLocationInfo != null
                && geoLocationInfo.getLocationType() != -1
                && StringUtils.isNotBlank(geoLocationInfo.getKeyName())
                && StringUtils.isNotBlank(geoLocationInfo.getLocationName())
                && StringUtils.isNotBlank(geoLocationInfo.getLocationAsciiName())
                && StringUtils.isNotBlank(geoLocationInfo.getLocationCode());
    }

    /**
     * Cache geo location info
     */
    private void cacheResult(String cacheKey, GeoLocationInfo geoLocationInfo) {
        redisClient.setex(cacheKey, JSON.toJSONString(geoLocationInfo), CACHE_TTL_SECONDS);
    }

    /**
     * Build GeoNames API request URL
     */
    private String buildSearchUrl(String location, LocationType locationType) {
        StringBuilder url = new StringBuilder(GEONAMES_API_BASE_URL)
                .append("?q=").append(URLEncoder.encode(location, StandardCharsets.UTF_8))
                .append("&maxRows=").append(MAX_SEARCH_ROWS)
                .append("&username=").append(geoUsername)
                .append("&lang=zh")
                .append("&style=FULL");

        appendFeatureFilters(url, locationType);
        return url.toString();
    }

    /**
     * Append feature filters based on location type
     */
    private void appendFeatureFilters(StringBuilder url, LocationType locationType) {
        switch (locationType) {
            case COUNTRY:
                url.append("&featureCode=PCLI");
                break;
            case REGION:
                url.append("&featureCode=ADM1&featureCode=ADM2");
                break;
            case CITY:
                url.append("&featureClass=P&orderby=population");
                break;
            default:
                break;
        }
    }

    /**
     * Parse API response result
     */
    private GeoLocationInfo parseResult(JSONObject content, String location, LocationType locationType,
                                        String country, String region) {
        JSONArray geonames = content.getJSONArray("geonames");
        if (CollectionUtils.isEmpty(geonames)) {
            return new GeoLocationInfo(locationType.getCode(), location);
        }
        return selectBestResult(geonames, locationType, location, country, region);
    }

    /**
     * Select best match from candidate results
     */
    private GeoLocationInfo selectBestResult(JSONArray geoNames, LocationType locationType,
                                             String location, String country, String region) {
        JSONObject bestResult = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int i = 0; i < geoNames.size(); i++) {
            JSONObject result = geoNames.getJSONObject(i);
            double score = calculateScore(result, location, locationType, country, region);

            if (score > bestScore) {
                bestScore = score;
                bestResult = result;
            }
        }

        JSONObject finalResult = bestResult != null ? bestResult : geoNames.getJSONObject(0);
        return buildGeoLocationInfo(finalResult, locationType, location);
    }

    /**
     * Build geo location info object
     */
    private GeoLocationInfo buildGeoLocationInfo(JSONObject result, LocationType locationType, String location) {
        return new GeoLocationInfo(
                locationType.getCode(),
                location,
                result.getString("name"),
                result.getString("asciiName"),
                result.getString("countryCode"));
    }

    /**
     * Calculate matching score for candidate result
     * <p>
     * Scoring dimensions:
     * 1. Feature type match
     * 2. Population size (logarithmic weight)
     * 3. Exact name match
     * 4. Context match (country/region)
     */
    private double calculateScore(JSONObject result, String location, LocationType locationType,
                                  String country, String region) {
        double score = 0;

        // 1. Feature type match score
        score += calculateFeatureScore(result, locationType);

        // 2. Population score
        score += calculatePopulationScore(result);

        // 3. Name match score
        score += calculateNameMatchScore(result, location);

        // 4. Context match score
        score += calculateContextScore(result, locationType, country, region);

        return score;
    }

    /**
     * Calculate feature type match score
     */
    private double calculateFeatureScore(JSONObject result, LocationType locationType) {
        String featureCode = result.getString("fcode");
        String featureClass = result.getString("fcl");
        double score = Double.NEGATIVE_INFINITY;

        switch (locationType) {
            case COUNTRY:
                if ("PCLI".equals(featureCode)) {
                    score += FEATURE_EXACT_MATCH_SCORE;
                } else {
                    score += "A".equals(featureClass) ? FEATURE_CLASS_MATCH_SCORE : 0;
                }
                break;
            case REGION:
                if ("ADM1".equals(featureCode) || "ADM2".equals(featureCode)) {
                    score += FEATURE_EXACT_MATCH_SCORE;
                } else {
                    score += "A".equals(featureClass) ? FEATURE_CLASS_MATCH_SCORE : 0;
                }
                break;
            case CITY:
                if ("PPLC".equals(featureCode) || "PPLA".equals(featureCode) || "PPL".equals(featureCode)) {
                    score += FEATURE_EXACT_MATCH_SCORE;
                } else {
                    score += "P".equals(featureClass) ? FEATURE_CLASS_MATCH_SCORE : 0;
                }
                break;
        }

        return score;
    }

    /**
     * Calculate population score
     */
    private double calculatePopulationScore(JSONObject result) {
        Long population = result.getLong("population");
        if (population != null && population > 0) {
            return Math.log10(population + 1) * POPULATION_WEIGHT;
        }
        return 0;
    }

    /**
     * Calculate name match score
     */
    private double calculateNameMatchScore(JSONObject result, String location) {
        String name = result.getString("name");
        String asciiName = result.getString("asciiName");

        if (Objects.equals(name, location) || Objects.equals(asciiName, location)) {
            return NAME_EXACT_MATCH_SCORE;
        }
        return 0;
    }

    /**
     * Calculate context match score
     */
    private double calculateContextScore(JSONObject result, LocationType locationType, String country, String region) {
        if (locationType == LocationType.REGION) {
            String countryName = result.getString("countryName");
            if (StringUtils.isNotBlank(countryName) && StringUtils.isNotBlank(country)
                    && countryName.equals(country)) {
                return CONTEXT_MATCH_SCORE;
            }
        } else if (locationType == LocationType.CITY) {
            String adminName1 = result.getString("adminName1");
            if (StringUtils.isNotBlank(adminName1) && StringUtils.isNotBlank(region)
                    && adminName1.equals(region)) {
                return CONTEXT_MATCH_SCORE;
            }
        }
        return 0;
    }


    public static void main(String[] args) {
        String a = "asda";
        String b = "";
        String c = "";
        boolean flag = StringUtils.isNotBlank(a) && StringUtils.isNotBlank(b) && StringUtils.isNotBlank(c);
        System.out.println("flag = " + flag);
    }
}
