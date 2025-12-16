package com.marketingkit.linkgo.domain.linkvisitlog.service;

import com.marketingkit.linkgo.domain.linkvisitlog.service.model.DeviceInfo;

/**
 * User-Agent Parse Service
 * Responsible for parsing User-Agent strings to extract device information
 * @author allen.lee
 * @date 2025/10/27
 */
public interface UserAgentParseService {
    
    /**
     * Parse User-Agent string and extract device information
     * 
     * @param userAgent User-Agent string from HTTP request
     * @return Parsed device information
     */
    DeviceInfo parse(String userAgent);
}

