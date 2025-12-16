package com.marketingkit.linkgo.infrastructure.util;

import lombok.Data;

/**
 * Device information anomaly detection utility class
 * Identify anomalies based on combinations of operating system, browser, and device type
 * @author allen.lee
 * @date 2025/10/21
 */
public class DeviceAbnormalDetector {



    /**
     * Risk control detection - Detect abnormal access based on risk control rules
     * This method implements 6 risk control rules for bot and automated access detection:
     * 1. OS Abnormal: Cloud/Google Cloud/Unknown/Linux/Ubuntu
     * 2. Device Type Abnormal: Bot/Unknown
     * 3. Device Brand Abnormal: Apache/Curl/GO/DingTalkBot/Python
     * 4. Desktop OS Mismatch: Desktop device with non-Windows/Mac OS and Unknown brand
     * 5. Browser Name Abnormal: Apache-HttpClient/Curl/Unknown
     * 6. Browser Name Keywords: Contains Bot/Robot/Go/Python
     * 
     * @param osName Operating system name
     * @param browserName Browser name
     * @param deviceType Device type
     * @param deviceBrand Device brand
     * @return Anomaly detection result
     */
    public static AbnormalResult detectRiskControl(String osName, String browserName, String deviceType, String deviceBrand) {
        AbnormalResult result = new AbnormalResult();
        result.setAbnormal(false);
        
        // Handle null values
        final String finalOsName = osName != null ? osName : "Unknown";
        final String finalBrowserName = browserName != null ? browserName : "Unknown";
        final String finalDeviceType = deviceType != null ? deviceType : "Unknown";
        final String finalDeviceBrand = deviceBrand != null ? deviceBrand : "Unknown";

        // Rule 1: Operating System Abnormal
        // Cloud systems, Linux or Ubuntu are not normal systems
        if (equalsIgnoreCase(finalOsName, "Cloud") ||
            equalsIgnoreCase(finalOsName, "Google Cloud") ||
            equalsIgnoreCase(finalOsName, "Unknown") ||
            equalsIgnoreCase(finalOsName, "Linux") ||
            equalsIgnoreCase(finalOsName, "Ubuntu")) {
            result.setAbnormal(true);
            result.setAbnormalType("OS_ABNORMAL");
            result.setAbnormalReason("Cloud system, Linux or Ubuntu are not normal systems");
            return result;
        }

        // Rule 2: Device Type Abnormal
        // Bot or Unknown device type indicates suspected bot or automated access
        if (equalsIgnoreCase(finalDeviceType, "Bot") || 
            equalsIgnoreCase(finalDeviceType, "Unknown")) {
            result.setAbnormal(true);
            result.setAbnormalType("DEVICE_TYPE_ABNORMAL");
            result.setAbnormalReason("Suspected bot or automated access");
            return result;
        }

        // Rule 3: Device Brand Abnormal
        // Apache, Curl, GO, DingTalkBot, Python indicate suspected bot or automated access
        if (equalsIgnoreCase(finalDeviceBrand, "Apache") ||
            equalsIgnoreCase(finalDeviceBrand, "Curl") ||
            equalsIgnoreCase(finalDeviceBrand, "GO") ||
            equalsIgnoreCase(finalDeviceBrand, "DingTalkBot") ||
            equalsIgnoreCase(finalDeviceBrand, "Python")) {
            result.setAbnormal(true);
            result.setAbnormalType("DEVICE_BRAND_ABNORMAL");
            result.setAbnormalReason("Suspected bot or automated access");
            return result;
        }

        // Rule 4: Desktop Device with Non-Windows/Mac OS and Unknown Brand
        // Desktop device type with OS other than Windows/Windows NT/Mac OS and Unknown brand
        if (equalsIgnoreCase(finalDeviceType, "Desktop") &&
            equalsIgnoreCase(finalDeviceBrand, "Unknown") &&
            !isWindowsOrMacOS(finalOsName)) {
            result.setAbnormal(true);
            result.setAbnormalType("DESKTOP_OS_MISMATCH");
            result.setAbnormalReason("Non-Windows and Mac desktop application");
            return result;
        }

        // Rule 5: Browser Name Exact Match Abnormal
        // Apache-HttpClient, Curl, Unknown are non-browser access
        if (equalsIgnoreCase(finalBrowserName, "Apache-HttpClient") ||
            equalsIgnoreCase(finalBrowserName, "Curl") ||
            equalsIgnoreCase(finalBrowserName, "Unknown")) {
            result.setAbnormal(true);
            result.setAbnormalType("BROWSER_NAME_ABNORMAL");
            result.setAbnormalReason("Non-browser access");
            return result;
        }

        // Rule 6: Browser Name Contains Keywords Abnormal
        // Browser name containing Bot, Robot, Go, Python are non-browser access
        if (containsIgnoreCase(finalBrowserName, "Bot") ||
            containsIgnoreCase(finalBrowserName, "Robot") ||
            containsIgnoreCase(finalBrowserName, "Go-") ||  // Go- to avoid matching "Google"
            containsIgnoreCase(finalBrowserName, "Python")) {
            result.setAbnormal(true);
            result.setAbnormalType("BROWSER_NAME_KEYWORD_ABNORMAL");
            result.setAbnormalReason("Non-browser access");
            return result;
        }

        return result;
    }

    /**
     * Check if two strings are equal (case insensitive)
     */
    private static boolean equalsIgnoreCase(String str1, String str2) {
        if (str1 == null || str2 == null) {
            return false;
        }
        return str1.equalsIgnoreCase(str2);
    }

    /**
     * Check if string contains another string (case insensitive)
     */
    private static boolean containsIgnoreCase(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return false;
        }
        return str.toLowerCase().contains(searchStr.toLowerCase());
    }

    /**
     * Check if the operating system is Windows or Mac
     */
    private static boolean isWindowsOrMacOS(String osName) {
        if (osName == null) {
            return false;
        }
        return equalsIgnoreCase(osName, "Windows") ||
               equalsIgnoreCase(osName, "Windows NT") ||
               containsIgnoreCase(osName, "Windows") ||
               equalsIgnoreCase(osName, "Mac OS") ||
               containsIgnoreCase(osName, "Mac");
    }

    /**
     * Anomaly detection result
     */
    @Data
    public static class AbnormalResult {
        // Is abnormal
        private boolean abnormal;
        // Abnormal type code
        private String abnormalType;
        // Abnormal reason description
        private String abnormalReason;
    }
}

