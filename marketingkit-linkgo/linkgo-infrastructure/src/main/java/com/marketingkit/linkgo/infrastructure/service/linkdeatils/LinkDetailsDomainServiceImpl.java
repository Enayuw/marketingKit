package com.marketingkit.linkgo.infrastructure.service.linkdeatils;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.base.Splitter;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.linkgo.domain.linkdetails.service.LinkDetailsDomainService;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkDetailsDTO;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.domain.service.redis.model.valobj.RateTimeUnitEnum;
import com.marketingkit.linkgo.infrastructure.db.mapper.*;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDetailsPO;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.regex.Pattern;
/**
 * Short Link Rule Implementation Class
 *
 * @date 2025/4/10
 */
@Slf4j
@Service
public class LinkDetailsDomainServiceImpl implements LinkDetailsDomainService {

    @Resource
    private ShortLinkDetailsMapper shortLinkDetailsMapper;

    @Resource
    private RedisClient redisClient;

    @Value("${shortLinkCode.codeLengthCustomizeList:7,10}")
    private List<Integer> codeLengthCustomizeList;

    // Salt value
    private final String BASE_SALT = "X#9zT!pL7@K5vQ3mR8sJ6*bE2nD0gF4y";
    private static final String REDIS_SHORT_LINK_KEY_PREFIX = "short_link:";
    private static final String REDIS_ACCESS_COUNT_KEY_PREFIX = "short_link_access:";
    private static final int REDIS_EXPIRE_DAYS = 1;

    private static String buildShortLinkRedisKey(String shortDomain, String shortUrl) {
        String d = shortDomain == null ? "" : shortDomain;
        String u = shortUrl == null ? "" : shortUrl;
        return REDIS_SHORT_LINK_KEY_PREFIX + d + ":" + u;
    }

    // Regex patterns for validation
    private static final Pattern HEX_1_DIGIT_PATTERN = Pattern.compile("[0-9a-f]{1}");
    private static final Pattern HEX_3_DIGIT_PATTERN = Pattern.compile("[0-9a-f]{3}");
    private static final Pattern BASE62_PATTERN = Pattern.compile("[0-9a-zA-Z]+");

    @Override
    public ShortLinkDetailsDTO getShortLink(String shortCode, String firstHost, String clientIp, String userAgent) {
        String shortDomain = firstHost == null ? "" : firstHost.trim();

        // 1. Short link validation (verify if the short link address is system-generated, prevent cache penetration)
        // Original short link = MD5(encoded short link + salt value) first 3 digits + encoded short link
        // Validation rule: Get the split short link, first 3 digits are MD5(encoded short link + salt value) first 3 digits,
        // the rest is the encoded short link. Parse the first three digits, remove system salt, then exactly match the short link value
        if (!isValidShortCode(shortCode)) {
            throw new BusinessException(String.valueOf(HttpServletResponse.SC_BAD_REQUEST), "Invalid short link code format");
        }

        // 2. Access frequency control (prevent high-frequency calls); scoped by short_domain + shortCode
        String accessCountKey = REDIS_ACCESS_COUNT_KEY_PREFIX + shortDomain + ":" + shortCode;
        boolean tried = redisClient.tryAcquire(accessCountKey, 5, 1, RateTimeUnitEnum.SECONDS);
        if (!tried) {
            throw new BusinessException(String.valueOf(HttpStatus.TOO_MANY_REQUESTS.value()), "Request too frequent, please try again later!");
        }

        // 3. Query Redis: key short_link:{short_domain}:{short_url}
        String redisKey = buildShortLinkRedisKey(shortDomain, shortCode);
        String shortLinkJson = redisClient.get(redisKey);
        ShortLinkDetailsPO shortLink;

        if (shortLinkJson != null) {
            // Redis hit, update expiration time
            shortLink = JSONUtil.toBean(shortLinkJson, ShortLinkDetailsPO.class);
            redisClient.expire(redisKey, REDIS_EXPIRE_DAYS * 24 * 60 * 60);
        } else {
            // Redis miss, query database by short_url + short_domain
            LambdaQueryWrapper<ShortLinkDetailsPO> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ShortLinkDetailsPO::getShortUrl, shortCode)
                    .eq(ShortLinkDetailsPO::getShortDomain, shortDomain)
                    .eq(ShortLinkDetailsPO::getDelFlag, 0);
            List<ShortLinkDetailsPO> shortLinkDetailsPOList = shortLinkDetailsMapper.selectList(wrapper);
            if (CollectionUtils.isEmpty(shortLinkDetailsPOList) || shortLinkDetailsPOList.size() != 1) {
                throw new BusinessException("Link does not exist or has expired");
            }
            shortLink = shortLinkDetailsPOList.get(0);
            redisClient.setex(buildShortLinkRedisKey(shortLink.getShortDomain(), shortCode),
                    JSONUtil.toJsonStr(shortLink), REDIS_EXPIRE_DAYS * 24 * 60 * 60);
        }
        ShortLinkDetailsDTO linkDetailsDTO = new ShortLinkDetailsDTO();
        BeanUtils.copyProperties(shortLink, linkDetailsDTO);
        // 5. Return target URL
        return linkDetailsDTO;
    }

    @Override
    public List<String> getSmsTemplates(String apiCode) {
        try {
            // Build query conditions
            List<String> authApiCodes = new ArrayList<>();
            if (StringUtils.isNotBlank(apiCode)) {
                authApiCodes = Splitter.on(",").splitToList(apiCode);
            }

            // Query distinct SMS templates from short link details
            return shortLinkDetailsMapper.selectDistinctSmsTemplates(authApiCodes);
        } catch (Exception e) {
            log.error("Failed to get SMS templates", e);
            throw new RuntimeException("Failed to get SMS templates: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> selectDetailsByRuleCodes(List<String> linkRuleCodes) {
        return shortLinkDetailsMapper.selectDetailsByRuleCodes(linkRuleCodes);

    }


    /* check if the short link code is valid
     * format: 3 digits of MD5 prefix + Base62 encoded short link value
     * validation rule: first 3 digits are MD5(encoded short link + salt value) first 3 digits,
     * the rest is the encoded short link. Parse the first three digits, remove system salt, then exactly match the short link value
     */
    private boolean isValidShortCode(String shortCode) {

        if (StringUtil.isNotEmpty(shortCode) && shortCode.length() == 10) {
            return isValidLongCode(shortCode);
        }
        if (shortCode == null || shortCode.length() < codeLengthCustomizeList.get(0)
                || shortCode.length() > codeLengthCustomizeList.get(1)) {
            log.warn("Short link code length is not enough: {}", shortCode);
            return false;
        }

        // Split short link: first 1 digits are MD5 prefix, the rest is base62 encoded short link value
        String prefix = shortCode.substring(0, 1);
        String base62Part = shortCode.substring(1);

        // Check if the prefix is hexadecimal character
        if (!HEX_1_DIGIT_PATTERN.matcher(prefix).matches()) {
            log.warn("The prefix of the short chain code is illegal: {}", prefix);
            return false;
        }

        // Verify that base62 part only contains valid characters (0-9, a-z, A-Z)
        if (!BASE62_PATTERN.matcher(base62Part).matches()) {
            log.warn("Short link code base62 part is invalid: {}", base62Part);
            return false;
        }

        // Use fixed salt value to recalculate MD5 prefix
        String expectedPrefix = cn.hutool.crypto.digest.MD5.create()
                .digestHex(base62Part + BASE_SALT)
                .substring(0, 1);

        // Compare calculated MD5 prefix with prefix in short link
        if (!expectedPrefix.equals(prefix)) {
            log.warn("Short chain code MD5 prefix verification failed, expected: {}, actual: {}", expectedPrefix, prefix);
            return false;
        }

        return true;
    }

    private boolean isValidLongCode(String shortCode) {
        if (shortCode == null || shortCode.length() < 10) {
            log.warn("Short link code length is not enough: {}", shortCode);
            return false;
        }

        // Split short link: first 3 digits are MD5 prefix, the rest is base62 encoded short link value
        String prefix = shortCode.substring(0, 3);
        String base62Part = shortCode.substring(3);

        // Check if the prefix is hexadecimal character
        if (!HEX_3_DIGIT_PATTERN.matcher(prefix).matches()) {
            log.warn("The prefix of the short chain code is illegal: {}", prefix);
            return false;
        }

        // Verify that base62 part only contains valid characters (0-9, a-z, A-Z)
        if (!BASE62_PATTERN.matcher(base62Part).matches()) {
            log.warn("Short link code base62 part is invalid: {}", base62Part);
            return false;
        }

        // Use fixed salt value to recalculate MD5 prefix
        String expectedPrefix = cn.hutool.crypto.digest.MD5.create()
                .digestHex(base62Part + BASE_SALT)
                .substring(0, 3);

        // Compare calculated MD5 prefix with prefix in short link
        if (!expectedPrefix.equals(prefix)) {
            log.warn("Short chain code MD5 prefix verification failed, expected: {}, actual: {}", expectedPrefix, prefix);
            return false;
        }

        return true;
    }

}

