package com.marketingkit.linkgo.infrastructure.service.linkvisitlog;

import com.marketingkit.linkgo.domain.linkvisitlog.service.UserAgentParseService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.DeviceInfo;
import com.marketingkit.linkgo.infrastructure.util.UserAgentParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * User-Agent Parse Service Implementation
 * Adapts the UserAgentParser utility to domain service interface
 * @author allen.lee
 * @date 2025/10/27
 */
@Slf4j
@Service
public class UserAgentParseServiceImpl implements UserAgentParseService {

    @Override
    public DeviceInfo parse(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return createUnknownDeviceInfo();
        }

        try {
            // Use existing UserAgentParser utility
            UserAgentParser.UserAgentInfo uaInfo = UserAgentParser.parse(userAgent);
            
            // Convert to domain model
            return DeviceInfo.builder()
                    .browserName(uaInfo.getBrowserName())
                    .browserVersion(uaInfo.getBrowserVersion())
                    .osName(uaInfo.getOsName())
                    .osVersion(uaInfo.getOsVersion())
                    .deviceType(uaInfo.getDeviceType())
                    .deviceBrand(uaInfo.getDeviceBrand())
                    .deviceModel(uaInfo.getDeviceModel())
                    .build();
                    
        } catch (Exception e) {
            log.warn("Failed to parse User-Agent: {}, error: {}", userAgent, e.getMessage());
            return createUnknownDeviceInfo();
        }
    }

    /**
     * Create default device info when parsing fails
     */
    private DeviceInfo createUnknownDeviceInfo() {
        return DeviceInfo.builder()
                .browserName("Unknown")
                .browserVersion("Unknown")
                .osName("Unknown")
                .osVersion("Unknown")
                .deviceType("Unknown")
                .deviceBrand("Unknown")
                .deviceModel("Unknown")
                .build();
    }
}

