package com.marketingkit.linkgo.infrastructure.service.linkdomain;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.marketingkit.common.constants.RedisKeyConstant;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.linkgo.domain.auth.AuthDomainService;
import com.marketingkit.linkgo.domain.auth.model.valobj.ThreeKeyEncryptEnum;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkdomain.LinkGoDoMainService;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkMessageDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkTransferRule;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkVisitResultDTO;
import com.marketingkit.linkgo.domain.service.redis.RedisClient;
import com.marketingkit.linkgo.infrastructure.db.dto.EncryptResult;
import com.marketingkit.linkgo.infrastructure.db.enums.SensitiveEncryptTypeEnum;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkDetailsMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkTransferRuleMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkVisitLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDetailsPO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkTransferRulePO;
import com.marketingkit.linkgo.infrastructure.util.DistributedIdGenerator;
import com.marketingkit.linkgo.infrastructure.util.EncryptValueUtil;
import com.marketingkit.linkgo.infrastructure.util.ShortLinkGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Short link service implementation class
 *
 * @author allen.lee
 * @date 2025/4/10
 */
@Slf4j
@Service
public class LinkGoDoMainServiceImpl implements LinkGoDoMainService {


    @Resource
    private RedisClient redisClient;

    @Resource
    private ShortLinkDetailsMapper shortLinkMapper;


    @Resource
    private EncryptValueUtil encryptValueUtil;

    @Resource
    private ShortLinkGenerator shortLinkGenerator;

    @Resource
    private ShortLinkVisitLogMapper shortLinkVisitLogMapper;

    @Resource
    AuthDomainService authDomainService;

    @Resource
    private ShortLinkTransferRuleMapper shortLinkTransferRuleMapper;

    // Salt value
    private final String BASE_SALT = "X#9zT!pL7@K5vQ3mR8sJ6*bE2nD0gF4y";
    private static final String REDIS_SHORT_LINK_KEY_PREFIX = "short_link:";
    private static final int REDIS_EXPIRE_DAYS = 1;

    /**
     * Redis key: short_link:{short_domain}:{short_url}, aligned with DB unique (short_url, short_domain).
     */
    private static String buildShortLinkRedisKey(String shortDomain, String shortUrl) {
        String d = shortDomain == null ? "" : shortDomain;
        String u = shortUrl == null ? "" : shortUrl;
        return REDIS_SHORT_LINK_KEY_PREFIX + d + ":" + u;
    }

    @Override
    public String createShortLink(String apiCode, ShortLinkTransferRule rule, JSONObject jsonParams,
                                  String linkRuleCode, String targetUrl) {

        String resultShortUrl = "";
        String resultTargetUrl = "";
        String shortUrl = "";

        try {
            // If rule exists, validate parameters according to rule type
            if (ObjectUtil.isEmpty(jsonParams)) {
                throw new BusinessException("Unique key parameter is empty");
            }

            String uniqueKey = rule.getTargetKey();
            String uniqueValue = jsonParams.get(uniqueKey).toString();
            String linkLengthType = jsonParams.getStr("linkLengthType");
            if (ObjectUtil.isEmpty(uniqueValue)) {
                throw new BusinessException("Unique key value is empty");
            }

            EncryptResult encryptResult = encryptValueUtil.buildEncryptValue(uniqueValue, SensitiveEncryptTypeEnum.CELL);
            String md5 = encryptResult.getMd5();
            String sha256 = encryptResult.getSha256();

            LambdaQueryWrapper<ShortLinkDetailsPO> wrapper = new LambdaQueryWrapper();
            wrapper.eq(ShortLinkDetailsPO::getLinkRuleCode, linkRuleCode)
                    .eq(ShortLinkDetailsPO::getTargetKey, uniqueValue)
                    .eq(ShortLinkDetailsPO::getShortDomain, rule.getShortDomain())
                    .eq(ShortLinkDetailsPO::getDelFlag, 0);
            List<ShortLinkDetailsPO> actionList = shortLinkMapper.selectList(wrapper);
            if (!CollectionUtils.isEmpty(actionList) && actionList.size() == 1) {
                ShortLinkDetailsPO existingLink = actionList.get(0);
                shortUrl = existingLink.getShortUrl();
            }
            if (ObjectUtil.isNotEmpty(shortUrl)) {
                resultShortUrl = getShortUrl(rule.getShortDomain(), shortUrl);
                return resultShortUrl;
            }

            resultTargetUrl = targetUrl;

            String shortCode = shortLinkGenerator.generateShortLink(BASE_SALT, linkLengthType);
            resultShortUrl = getShortUrl(rule.getShortDomain(), shortCode);
            log.warn("Link generated successfully: {}", resultShortUrl);

            ShortLinkDetailsPO shortLink = ShortLinkDetailsPO.builder()
                    .linkRuleCode(rule.getLinkRuleCode())
                    .apiCode(apiCode)
                    .targetKeyMd5(md5)
                    .targetKeySha256(sha256)
                    .shortUrl(shortCode)
                    .targetUrl(resultTargetUrl)
                    .shortDomain(rule.getShortDomain())
                    .targetKey(uniqueValue)
                    .validStartDate(rule.getValidStartDate())
                    .validEndDate(rule.getValidEndDate())
                    .linkParams(jsonParams.toString())
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .delFlag(0)
                    .build();

            shortLinkMapper.insert(shortLink);
            redisClient.setex(buildShortLinkRedisKey(rule.getShortDomain(), shortCode),
                    JSONUtil.toJsonStr(shortLink), REDIS_EXPIRE_DAYS * 24 * 60 * 60);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(), "Failed to generate link! Error message: " +
                    "e.getMessage(),"), e);
            throw new BusinessException(e.getMessage());
        }
        return resultShortUrl;
    }

    private String getShortUrl(String shortDomain, String shortCode) {
        return shortDomain.concat("/").concat(shortCode);
    }

    @Override
    public PageResultReturnDTO selectRuleDetailByPage(String shortUrl, String linkRuleCode, String queryStartTime, String queryEndTime, int current, int size) {
        PageResultReturnDTO resultReturnDTO = new PageResultReturnDTO();
        LambdaQueryWrapper<ShortLinkTransferRulePO> wrapper = new LambdaQueryWrapper();
        wrapper.eq(ShortLinkTransferRulePO::getLinkRuleCode, linkRuleCode);
        ShortLinkTransferRulePO transferRule = shortLinkTransferRuleMapper.selectOne(wrapper);
        Page<ShortLinkVisitResultDTO> page = new Page<>(current, size);
        Page<ShortLinkVisitResultDTO> result = shortLinkVisitLogMapper.getVisitDetail(page, shortUrl, linkRuleCode, queryStartTime, queryEndTime);
        if ("cell".equals(transferRule.getTargetKey())) {
            ThreeKeyEncryptEnum encryptEnum = authDomainService.getThreeKeyEncryptType(transferRule.getApiCode());
            result.getRecords().forEach(item -> {
                if (encryptEnum == ThreeKeyEncryptEnum.md5) {
                    item.setTargetKey(item.getTargetKeyMd5());
                } else {
                    item.setTargetKey(item.getTargetKeySha256());
                }
            });
        }
        BeanUtils.copyProperties(result, resultReturnDTO);
        return resultReturnDTO;
    }


    @Override
    public BatchLinkResDTO createBatchShortLink(String apiCode, ShortLinkTransferRule rule, String linkRuleCode, String batchLinkParams) {

        try {
            BatchLinkResDTO linkResDTO = new BatchLinkResDTO();
            linkResDTO.setApiCode(apiCode);
            linkResDTO.setLinkRuleCode(linkRuleCode);
            List<BatchLinkMessageDTO> batchLinkMsgList = JSON.parseObject(batchLinkParams, new TypeReference<List<BatchLinkMessageDTO>>() {
            }.getType());
            if (CollectionUtils.isEmpty(batchLinkMsgList)) {
                throw new BusinessException("Batch parameters are empty");
            }
            batchLinkMsgList.forEach(linkMessag -> {
                if (StringUtils.isEmpty(linkMessag.getLongLinkUrl()) || StringUtils.isEmpty(linkMessag.getCell())) {
                    throw new BusinessException("cell or longLinkUrl  are empty");
                }
            });
            Map<String, String> redisKeyValues = new HashMap<>();
            List<ShortLinkDetailsPO> newShortLinkList = new ArrayList<>();
            List<String> cellList = batchLinkMsgList.stream().map(BatchLinkMessageDTO::getCell).collect(Collectors.toList());
            // Batch query existing short links
            LambdaQueryWrapper<ShortLinkDetailsPO> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ShortLinkDetailsPO::getLinkRuleCode, linkRuleCode)
                    .in(ShortLinkDetailsPO::getTargetKey, cellList)
                    .eq(ShortLinkDetailsPO::getShortDomain, rule.getShortDomain())
                    .eq(ShortLinkDetailsPO::getDelFlag, 0);
            List<ShortLinkDetailsPO> existingLinks = shortLinkMapper.selectList(wrapper);
            Map<String, ShortLinkDetailsPO> existingShortLinkMap = existingLinks.stream().collect(Collectors.toMap(ShortLinkDetailsPO::getTargetKey, detail -> detail,
                    (oldValue, newValue) -> newValue));
            batchLinkMsgList.forEach(linkMsg -> {
                ShortLinkDetailsPO existingLink = existingShortLinkMap.get(linkMsg.getCell());
                if (Objects.nonNull(existingLink)) {
                    linkMsg.setShortLinkUrl(getShortUrl(rule.getShortDomain(), existingLink.getShortUrl()));
                } else {
                    // Generate short link (standard length for batch creation)
                    String shortCode = shortLinkGenerator.generateShortLink(BASE_SALT);
                    linkMsg.setShortLinkUrl(getShortUrl(rule.getShortDomain(), shortCode));
                    EncryptResult encryptResult = encryptValueUtil.buildEncryptValue(linkMsg.getCell(), SensitiveEncryptTypeEnum.CELL);
                    String md5 = encryptResult.getMd5();
                    String sha256 = encryptResult.getSha256();
                    // Build short link entity
                    ShortLinkDetailsPO shortLink = ShortLinkDetailsPO.builder()
                            .linkRuleCode(rule.getLinkRuleCode())
                            .apiCode(apiCode)
                            .targetKeyMd5(md5)
                            .targetKeySha256(sha256)
                            .shortUrl(shortCode)
                            .targetUrl(linkMsg.getLongLinkUrl())
                            .shortDomain(rule.getShortDomain())
                            .targetKey(linkMsg.getCell())
                            .validStartDate(rule.getValidStartDate())
                            .validEndDate(rule.getValidEndDate())
                            .createTime(LocalDateTime.now())
                            .updateTime(LocalDateTime.now())
                            .delFlag(0)
                            .build();
                    newShortLinkList.add(shortLink);
                    String redisKey = buildShortLinkRedisKey(rule.getShortDomain(), shortCode);
                    redisKeyValues.put(redisKey, JSONUtil.toJsonStr(shortLink));
                }
            });
            linkResDTO.setBatchLinkMessageDTOList(batchLinkMsgList);
            // Batch insert to MySQL and Redis
            if (!CollectionUtils.isEmpty(newShortLinkList)) {
                shortLinkMapper.batchInsert(newShortLinkList);
                try {
                    // Set Redis cache
                    for (Map.Entry<String, String> entry : redisKeyValues.entrySet()) {
                        redisClient.setex(entry.getKey(), entry.getValue(), REDIS_EXPIRE_DAYS * 24 * 60 * 60);
                    }
                } catch (Exception e) {
                    log.warn("Exception occurred when batch generating short links and storing to Redis={}", e);
                }
            }
            return linkResDTO;

        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Batch short link generation failed! Error message: " + e.getMessage()), e);
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    public String createGroupShortLink(ShortLinkTransferRule rule, String paramStr, String targetUrl
            , Integer keyLength, String webhookScene, Boolean webhook, String phoneNumber) {
        String shortUrl = null;
        String resultShortUrl;
        String string = DistributedIdGenerator.nextId() + webhookScene;
        String lockKey = RedisKeyConstant.RULE_GROUP_CREATE_RULE.concat(":").concat("lock:linkCode:create").concat(":").concat(webhookScene);
        redisClient.lock(lockKey, string);
        try {
            LambdaQueryWrapper<ShortLinkDetailsPO> query2Wrapper = new LambdaQueryWrapper<>();
            query2Wrapper.eq(ShortLinkDetailsPO::getLinkRuleCode, rule.getLinkRuleCode())
                    .eq(ShortLinkDetailsPO::getRuleGroupCode, rule.getRuleGroupCode())
                    .eq(ShortLinkDetailsPO::getTargetKey, webhookScene)
                    .eq(ShortLinkDetailsPO::getShortDomain, rule.getShortDomain())
                    .eq(ShortLinkDetailsPO::getDelFlag, 0);
            query2Wrapper.select(ShortLinkDetailsPO::getShortUrl);
            List<ShortLinkDetailsPO> actionList = shortLinkMapper.selectList(query2Wrapper);
            if (!CollectionUtils.isEmpty(actionList) && actionList.size() == 1) {
                ShortLinkDetailsPO existingLink = actionList.get(0);
                shortUrl = existingLink.getShortUrl();
            }
            if (ObjectUtil.isNotEmpty(shortUrl)) {
                resultShortUrl = getShortUrl(rule.getShortDomain(), shortUrl);
                return resultShortUrl;
            }
            int count = 1;
            do {
                // Generate short link
                String shortCode = shortLinkGenerator.generateShortLink(BASE_SALT, keyLength);
                String redisKey = buildShortLinkRedisKey(rule.getShortDomain(), shortCode);
                try {
                    Boolean exists = redisClient.exists(redisKey);
                    if (exists) {
                        count++;
                        continue;
                    }
                    resultShortUrl = getShortUrl(rule.getShortDomain(), shortCode);
                    EncryptResult encryptResult = encryptValueUtil.buildEncryptValue(webhookScene, SensitiveEncryptTypeEnum.CELL);
                    String md5 = encryptResult.getMd5();
                    String sha256 = encryptResult.getSha256();
                    // Build short link entity
                    ShortLinkDetailsPO shortLink = ShortLinkDetailsPO.builder()
                            .linkRuleCode(rule.getLinkRuleCode())
                            .apiCode(rule.getApiCode())
                            .shortUrl(shortCode)
                            .targetUrl(targetUrl)
                            .shortDomain(rule.getShortDomain())
                            .targetKeyMd5(md5)
                            .targetKeySha256(sha256)
                            .targetKey(webhookScene)
                            .validStartDate(rule.getValidStartDate())
                            .validEndDate(rule.getValidEndDate())
                            .linkParams(paramStr)
                            .createTime(LocalDateTime.now())
                            .updateTime(LocalDateTime.now())
                            .delFlag(0)
                            .webhookEnabled((byte) (webhook ? 1 : 0))
                            .linkCodeLength(keyLength)
                            .ruleGroupCode(rule.getRuleGroupCode())
                            .phoneNumber(phoneNumber)
                            .build();
                    // Save to database
                    shortLinkMapper.insert(shortLink);
                    // Save to Redis cache
                    redisClient.setex(redisKey, JSONUtil.toJsonStr(shortLink), REDIS_EXPIRE_DAYS * 24 * 60 * 60);
                    return resultShortUrl;
                } catch (DuplicateKeyException e) {
                    log.warn("Duplicate key exception occurred when generating short link! Error message: {},shortCode:{},webhookScene:{}"
                            , e.getMessage(), shortCode, webhookScene);
                    count++;
                } catch (Exception e) {
                    log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                            "Failed to generate link! Error message: " +
                            "e.getMessage(),"), e);
                    throw new BusinessException(e.getMessage());
                }
            } while (count <= 3);
        } catch (Exception e) {
            log.warn(e.getMessage(), e);
        } finally {
            redisClient.unlock(lockKey, string);
        }
        throw new BusinessException("Short link code generation failed");
    }
}
