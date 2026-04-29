package com.marketingkit.linkgo.domain.linkvisitlog.service;

import com.alibaba.fastjson.JSONObject;
import java.time.LocalDate;

/**
 * IP blacklist monitor by country service interface
 * @date 2026/04/21
 */
public interface IpBlacklistMonitorByCountryService {

    /**
     * Execute IP blacklist monitoring task (by country dimension)
     *
     * @param targetDate Target date
     * @param config Config JSON object
     * @return Number of IPs processed
     */
    int monitorAndBlockAbnormalIps(LocalDate targetDate, JSONObject config);
}
