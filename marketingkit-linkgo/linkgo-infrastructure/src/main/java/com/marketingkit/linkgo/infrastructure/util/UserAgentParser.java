package com.marketingkit.linkgo.infrastructure.util;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;

/**
 * User-Agent parsing utility class using Yauaa
 * @author allen.lee
 * @date 2025/10/21
 */
@Slf4j
public class UserAgentParser {

    private static final UserAgentAnalyzer UA_ANALYZER;

    static {
        try {
            UA_ANALYZER = UserAgentAnalyzer
                    .newBuilder()
                    .hideMatcherLoadStats()
                    .withCache(10000)
                    .build();
            log.info("Yauaa UserAgentAnalyzer initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize Yauaa UserAgentAnalyzer", e);
            throw new RuntimeException("Failed to initialize Yauaa UserAgentAnalyzer", e);
        }
    }

    /**
     * Parse User-Agent string
     * @param userAgent User-Agent string
     * @return Parsing result
     */
    public static UserAgentInfo parse(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return UserAgentInfo.empty();
        }

        try {
            UserAgent parsedUA = UA_ANALYZER.parse(userAgent);
            
            UserAgentInfo info = new UserAgentInfo();
            
            // Browser information
            String agentName = parsedUA.getValue("AgentName");
            String agentVersion = parsedUA.getValue("AgentVersion");
            info.setBrowserName(normalizeValue(agentName));
            info.setBrowserVersion(normalizeValue(agentVersion));
            
            // Operating system information
            String osName = parsedUA.getValue("OperatingSystemName");
            String osVersion = parsedUA.getValue("OperatingSystemVersion");
            info.setOsName(normalizeValue(osName));
            info.setOsVersion(normalizeValue(osVersion));
            
            // Device information
            String deviceClass = parsedUA.getValue("DeviceClass");
            String deviceBrand = parsedUA.getValue("DeviceBrand");
            String deviceName = parsedUA.getValue("DeviceName");
            
            // Try alternative fields if primary fields are empty
            if (isUnknownOrEmpty(deviceBrand)) {
                deviceBrand = parsedUA.getValue("DeviceBrand");
            }
            
            info.setDeviceType(normalizeDeviceClass(deviceClass));
            info.setDeviceBrand(normalizeValue(deviceBrand));
            info.setDeviceModel(normalizeValue(deviceName));
            
            // If Yauaa can't identify brand/model, use fallback
            if (info.getDeviceBrand() == null || isUnknownOrEmpty(deviceName)) {
                extractDeviceFromUA(userAgent, info);
            }
            
            log.debug("Parsed UA - Browser: {} {}, OS: {} {}, Device: {} {}", 
                    info.getBrowserName(), info.getBrowserVersion(),
                    info.getOsName(), info.getOsVersion(),
                    info.getDeviceBrand(), info.getDeviceType());
            
            return info;
        } catch (Exception e) {
            log.error("Failed to parse User-Agent: {}", userAgent, e);
            return UserAgentInfo.empty();
        }
    }

    /**
     * Check if value is unknown or empty
     */
    private static boolean isUnknownOrEmpty(String value) {
        return value == null || value.isBlank() || 
               "Unknown".equalsIgnoreCase(value) || "??".equals(value);
    }

    /**
     * Normalize value - handle Unknown and empty values
     */
    private static String normalizeValue(String value) {
        if (isUnknownOrEmpty(value)) {
            return "Unknown";
        }
        return value.trim();
    }

    /**
     * Normalize device class to device type
     */
    private static String normalizeDeviceClass(String deviceClass) {
        if (deviceClass == null || deviceClass.isBlank() || "Unknown".equalsIgnoreCase(deviceClass)) {
            return "Unknown";
        }
        
        String normalized = deviceClass.trim();
        
        // Map Yauaa device classes to our device types
        switch (normalized) {
            case "Phone":
            case "Mobile":
                return "Mobile";
            case "Tablet":
                return "Tablet";
            case "Desktop":
                return "Desktop";
            case "Robot":
                return "Bot";
            case "TV":
                return "TV";
            case "Game Console":
                return "Console";
            case "Watch":
                return "Watch";
            case "Virtual Reality":
                return "VR";
            case "eReader":
                return "eReader";
            default:
                return normalized;
        }
    }

    /**
     * Extract device brand from UA string as fallback
     */
    private static void extractDeviceFromUA(String userAgent, UserAgentInfo info) {
        if (userAgent == null || userAgent.isEmpty()) {
            return;
        }
        
        String ua = userAgent.toLowerCase();
        
        // Try to identify brand from UA keywords
        if (info.getDeviceBrand() == null || "Unknown".equals(info.getDeviceBrand())) {
            String brand = identifyBrandFromUA(ua);
            if (brand != null) {
                info.setDeviceBrand(brand);
            }
        }
    }

    /**
     * Identify brand from UA string
     */
    private static String identifyBrandFromUA(String ua) {
        if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ipod") || ua.contains("macintosh")) {
            return "Apple";
        } else if (ua.contains("samsung") || ua.contains("sm-") || ua.contains("galaxy")) {
            return "Samsung";
        } else if (ua.contains("huawei") || ua.contains("harmonyos") || ua.contains("openharmony")) {
            return "Huawei";
        } else if (ua.contains("xiaomi") || ua.contains("redmi") || ua.contains("poco")) {
            return "Xiaomi";
        } else if (ua.contains("oppo") || ua.contains("heytapbrowser")) {
            return "OPPO";
        } else if (ua.contains("vivo")) {
            return "vivo";
        } else if (ua.contains("oneplus")) {
            return "OnePlus";
        } else if (ua.contains("realme")) {
            return "Realme";
        } else if (ua.contains("honor")) {
            return "Honor";
        } else if (ua.contains("meizu")) {
            return "Meizu";
        } else if (ua.contains("lenovo")) {
            return "Lenovo";
        } else if (ua.contains("motorola") || ua.contains("moto")) {
            return "Motorola";
        } else if (ua.contains("nokia")) {
            return "Nokia";
        } else if (ua.contains("sony") || ua.contains("xperia")) {
            return "Sony";
        } else if (ua.contains("lg")) {
            return "LG";
        } else if (ua.contains("htc")) {
            return "HTC";
        } else if (ua.contains("asus")) {
            return "Asus";
        } else if (ua.contains("zte")) {
            return "ZTE";
        } else if (ua.contains("pixel")) {
            return "Google";
        } else if (ua.contains("windows")) {
            return "Microsoft";
        } else if (ua.contains("linux")) {
            return "Linux";
        }
        
        return null;
    }

    /**
     * User-Agent parsing result information
     */
    @Data
    public static class UserAgentInfo {
        // Browser information
        private String browserName;
        private String browserVersion;
        
        // Operating system information
        private String osName;
        private String osVersion;
        
        // Device information
        private String deviceType;
        private String deviceBrand;
        private String deviceModel;

        /**
         * Create empty parsing result with Unknown values
         */
        public static UserAgentInfo empty() {
            UserAgentInfo info = new UserAgentInfo();
            info.setBrowserName("Unknown");
            info.setBrowserVersion("Unknown");
            info.setOsName("Unknown");
            info.setOsVersion("Unknown");
            info.setDeviceType("Unknown");
            info.setDeviceBrand("Unknown");
            info.setDeviceModel("Unknown");
            return info;
        }
    }
}

