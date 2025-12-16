package com.marketingkit.linkgo.infrastructure.service.linkvisitlog;

import com.marketingkit.linkgo.domain.linkvisitlog.service.IpBlacklistMonitorService;
import com.marketingkit.linkgo.infrastructure.db.mapper.IpBlacklistMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkVisitLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.IpBlacklistPO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * IP blacklist monitoring service implementation
 * @author allen.lee
 * @date 2025/10/21
 */
@Service
@Slf4j
public class IpBlacklistMonitorServiceImpl implements IpBlacklistMonitorService {

    @Resource
    private ShortLinkVisitLogMapper visitLogMapper;
    
    @Resource
    private IpBlacklistMapper ipBlacklistMapper;
    
    /**
     * Threshold for single link visit count
     * IPs accessing the same short link more than this number of times in one day will be blacklisted
     */
    private static final int SINGLE_LINK_THRESHOLD = 15;
    
    /**
     * Threshold for different target_keys (phone numbers) visit count
     * IPs accessing more than this number of different phone numbers in one day will be blacklisted
     */
    private static final int DIFFERENT_TARGET_KEY_THRESHOLD = 5;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int monitorAndBlockAbnormalIps(LocalDate targetDate) {

        Set<String> blockedIps = new HashSet<>();
        
        // Rule 1: Query IPs that access the same short link more than 15 times
        List<Map<String, Object>> singleLinkAbusers = visitLogMapper.findIpExceedingSingleLinkLimit(
            targetDate, SINGLE_LINK_THRESHOLD);
        
        for (Map<String, Object> stat : singleLinkAbusers) {
            String ip = (String) stat.get("ip");
            Integer maxVisitCount = ((Number) stat.get("maxVisitCount")).intValue();
            
            if (blockedIps.contains(ip)) {
                continue;
            }
            
            // Check if IP is already in blacklist
            if (!isIpInBlacklist(ip)) {
                String reason = String.format("Daily access to single link exceeds %d times (actual: %d times)", 
                    SINGLE_LINK_THRESHOLD, maxVisitCount);
                addToBlacklist(ip, reason);
                blockedIps.add(ip);
                log.warn("IP {} added to blacklist, reason: {}", ip, reason);
            }
        }
        
        // Rule 2: Query IPs that access different target_keys (phone numbers) exceeding threshold
        List<Map<String, Object>> targetKeyAbusers = visitLogMapper.findIpExceedingDifferentTargetKeyLimit(
            targetDate, DIFFERENT_TARGET_KEY_THRESHOLD);
        
        for (Map<String, Object> stat : targetKeyAbusers) {
            String ip = (String) stat.get("ip");
            Integer targetKeyCount = ((Number) stat.get("targetKeyCount")).intValue();
            
            if (blockedIps.contains(ip)) {
                continue;
            }
            
            // Check if IP is already in blacklist
            if (!isIpInBlacklist(ip)) {
                String reason = String.format("Daily access to different phone numbers exceeds %d (actual: %d)", 
                    DIFFERENT_TARGET_KEY_THRESHOLD, targetKeyCount);
                addToBlacklist(ip, reason);
                blockedIps.add(ip);
                log.warn("IP {} added to blacklist, reason: {}", ip, reason);
            }
        }
        
        int totalBlocked = blockedIps.size();

        return totalBlocked;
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
}

