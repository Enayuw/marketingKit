package com.marketingkit.linkgo.domain.linkvisitlog.service;

import java.time.LocalDate;

/**
 * IP blacklist monitoring service
 * @author allen.lee
 * @date 2025/10/21
 */
public interface IpBlacklistMonitorService {

    /**
     * Execute IP blacklist monitoring task
     * Detect and process IP addresses that meet blacklist conditions:
     * 1. IPs accessing the same short link more than 15 times in one day will be blacklisted
     * 2. IPs accessing more than 5 different phone numbers (target_key) in one day will be blacklisted
     * 
     * @param targetDate Target date
     * @return Number of IPs processed
     */
    int monitorAndBlockAbnormalIps(LocalDate targetDate);
}

