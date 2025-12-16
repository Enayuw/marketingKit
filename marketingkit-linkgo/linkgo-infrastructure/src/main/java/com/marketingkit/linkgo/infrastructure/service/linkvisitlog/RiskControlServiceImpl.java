package com.marketingkit.linkgo.infrastructure.service.linkvisitlog;

import com.marketingkit.linkgo.domain.linkvisitlog.service.RiskControlService;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.DeviceInfo;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.RiskAssessmentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Risk Control Service Implementation
 * Implements device access risk assessment based on 6 business rules
 * @author allen.lee
 * @date 2025/10/27
 */
@Slf4j
@Service
public class RiskControlServiceImpl implements RiskControlService {

    @Override
    public RiskAssessmentResult assessRisk(DeviceInfo deviceInfo) {
        if (deviceInfo == null) {
            return RiskAssessmentResult.normal();
        }
        
        // Extract device information with null safety
        String osName = deviceInfo.getOsName() != null ? deviceInfo.getOsName() : "Unknown";
        String browserName = deviceInfo.getBrowserName() != null ? deviceInfo.getBrowserName() : "Unknown";
        String deviceType = deviceInfo.getDeviceType() != null ? deviceInfo.getDeviceType() : "Unknown";
        String deviceBrand = deviceInfo.getDeviceBrand() != null ? deviceInfo.getDeviceBrand() : "Unknown";

        // Rule 1: Operating System Abnormal
        if (isOsAbnormal(osName)) {
            return RiskAssessmentResult.abnormal(
                    "OS_ABNORMAL",
                    "Cloud system, Linux or Ubuntu are not normal systems"
            );
        }

        // Rule 2: Device Type Abnormal
        if (isDeviceTypeAbnormal(deviceType)) {
            return RiskAssessmentResult.abnormal(
                    "DEVICE_TYPE_ABNORMAL",
                    "Suspected bot or automated access"
            );
        }

        // Rule 3: Device Brand Abnormal
        if (isDeviceBrandAbnormal(deviceBrand)) {
            return RiskAssessmentResult.abnormal(
                    "DEVICE_BRAND_ABNORMAL",
                    "Suspected bot or automated access"
            );
        }

        // Rule 4: Desktop Device with Non-Windows/Mac OS and Unknown Brand
        if (isDesktopOsMismatch(deviceType, osName, deviceBrand)) {
            return RiskAssessmentResult.abnormal(
                    "DESKTOP_OS_MISMATCH",
                    "Non-Windows and Mac desktop application"
            );
        }

        // Rule 5: Browser Name Exact Match Abnormal
        if (isBrowserNameAbnormal(browserName)) {
            return RiskAssessmentResult.abnormal(
                    "BROWSER_NAME_ABNORMAL",
                    "Non-browser access"
            );
        }

        // Rule 6: Browser Name Contains Keywords Abnormal
        if (hasBrowserKeywordAbnormal(browserName)) {
            return RiskAssessmentResult.abnormal(
                    "BROWSER_NAME_KEYWORD_ABNORMAL",
                    "Non-browser access"
            );
        }

        return RiskAssessmentResult.normal();
    }

    /**
     * Rule 1: Check if operating system is abnormal
     */
    private boolean isOsAbnormal(String osName) {
        return equalsIgnoreCase(osName, "Cloud") ||
               equalsIgnoreCase(osName, "Google Cloud") ||
               equalsIgnoreCase(osName, "Unknown") ||
               equalsIgnoreCase(osName, "Linux") ||
               equalsIgnoreCase(osName, "Ubuntu");
    }

    /**
     * Rule 2: Check if device type is abnormal
     */
    private boolean isDeviceTypeAbnormal(String deviceType) {
        return equalsIgnoreCase(deviceType, "Bot") ||
               equalsIgnoreCase(deviceType, "Unknown");
    }

    /**
     * Rule 3: Check if device brand is abnormal
     */
    private boolean isDeviceBrandAbnormal(String deviceBrand) {
        return equalsIgnoreCase(deviceBrand, "Apache") ||
               equalsIgnoreCase(deviceBrand, "Curl") ||
               equalsIgnoreCase(deviceBrand, "GO") ||
               equalsIgnoreCase(deviceBrand, "DingTalkBot") ||
               equalsIgnoreCase(deviceBrand, "Python");
    }

    /**
     * Rule 4: Check desktop OS mismatch
     */
    private boolean isDesktopOsMismatch(String deviceType, String osName, String deviceBrand) {
        return equalsIgnoreCase(deviceType, "Desktop") &&
               equalsIgnoreCase(deviceBrand, "Unknown") &&
               !isWindowsOrMacOS(osName);
    }

    /**
     * Check if the operating system is Windows or Mac
     */
    private boolean isWindowsOrMacOS(String osName) {
        return equalsIgnoreCase(osName, "Windows") ||
               equalsIgnoreCase(osName, "Windows NT") ||
               containsIgnoreCase(osName, "Windows") ||
               equalsIgnoreCase(osName, "Mac OS") ||
               containsIgnoreCase(osName, "Mac");
    }

    /**
     * Rule 5: Check if browser name is abnormal (exact match)
     */
    private boolean isBrowserNameAbnormal(String browserName) {
        return equalsIgnoreCase(browserName, "Apache-HttpClient") ||
               equalsIgnoreCase(browserName, "Curl") ||
               equalsIgnoreCase(browserName, "Unknown");
    }

    /**
     * Rule 6: Check if browser name contains abnormal keywords
     */
    private boolean hasBrowserKeywordAbnormal(String browserName) {
        return containsIgnoreCase(browserName, "Bot") ||
               containsIgnoreCase(browserName, "Robot") ||
               containsIgnoreCase(browserName, "Go-") ||
               containsIgnoreCase(browserName, "Python");
    }

    /**
     * Case-insensitive string equality check
     */
    private boolean equalsIgnoreCase(String str1, String str2) {
        if (str1 == null || str2 == null) {
            return false;
        }
        return str1.equalsIgnoreCase(str2);
    }

    /**
     * Case-insensitive string contains check
     */
    private boolean containsIgnoreCase(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return false;
        }
        return str.toLowerCase().contains(searchStr.toLowerCase());
    }
}

