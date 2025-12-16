package com.marketingkit.linkgo.infrastructure.util;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * User-Agent parsing utility class
 * Used to extract device brand and model information from HTTP request User-Agent
 */
@Slf4j
public class UserAgentUtil {

    // Mobile device regular expression
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
            "(?i)(iPhone|iPod|iPad|Android|BlackBerry|BB10|Symbian|IEMobile|Windows Phone|Kindle|Silk)");

    // Brand and model extraction regular expressions
    private static final Map<String, Pattern> BRAND_MODEL_PATTERNS = new HashMap<>();

    // General Android extraction regular expressions
    private static final Map<String, Pattern> ANDROID_NORMAL_PATTERNS = new HashMap<>();

    // Operating system identification mapping
    private static final Map<String, String> OS_KEYWORDS = new HashMap<>();

    static {
        // Initialize brand and model matching patterns
        BRAND_MODEL_PATTERNS.put("HUAWEI", Pattern.compile("(?i)(HUAWEI[ _-]?([^;/)\\s]+)|HarmonyOS;\\s*([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Xiaomi", Pattern.compile("(?i)(MI[ _-]?([^;/)\\s]+)|Redmi[ _-]?([^;/)\\s]+)|POCO[ _-]?([^;/)\\s]+)|HM[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("OPPO", Pattern.compile("(?i)(OPPO[ _-]?([^;/)\\s]+)|PAFM00|PBBM00|PBCM\\d+|PBDM\\d+|PBEM\\d+|PCHM\\d+|PCKM\\d+|PCLM\\d+|PCNM\\d+|PCRM\\d+|PDEM\\d+|PDNM\\d+|PDPM\\d+|PDRM\\d+|PDVM\\d+|PDYM\\d+|PEGM\\d+|PEHM\\d+|PENM\\d+|PERM\\d+|PESM\\d+|PFEM\\d+|PFGM\\d+|CPH\\d+)"));
        BRAND_MODEL_PATTERNS.put("vivo", Pattern.compile("(?i)(vivo[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Coolpad", Pattern.compile("(?i)(Coolpad[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Samsung", Pattern.compile("(?i)(SAMSUNG[ _-]?([^;/)\\s]+)|SM-([A-Za-z0-9]+)|GT-([A-Za-z0-9]+)|SCH-([A-Za-z0-9]+)|SHV-([A-Za-z0-9]+))"));
        BRAND_MODEL_PATTERNS.put("OnePlus", Pattern.compile("(?i)(OnePlus[ _-]?([^;/)\\s]+)|ONEPLUS[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Realme", Pattern.compile("(?i)(Realme[ _-]?([^;/)\\s]+)|RMX([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Lenovo", Pattern.compile("(?i)(Lenovo[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("ZTE", Pattern.compile("(?i)(ZTE[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Meizu", Pattern.compile("(?i)(Meizu[ _-]?([^;/)\\s]+)|MZ-([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Nokia", Pattern.compile("(?i)(Nokia[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("LG", Pattern.compile("(?i)(LG[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("HTC", Pattern.compile("(?i)(HTC[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Motorola", Pattern.compile("(?i)(Motorola[ _-]?([^;/)\\s]+)|Moto[ _-]?([^;/)\\s]+))"));
        BRAND_MODEL_PATTERNS.put("Google", Pattern.compile("(?i)(Pixel[ _-]?([^;/)\\s]+))"));

        // General Android device patterns
        ANDROID_NORMAL_PATTERNS.put("Android", Pattern.compile("(?i)Android[^;]*;(?:\\s*[a-z]{2}(?:-[a-z]{2})?;)?\\s*([^;)]+?)(?:\\s+Build/|\\s*\\)|$)"));

        // Initialize operating system keyword mapping
        OS_KEYWORDS.put("Windows", "Windows");
        OS_KEYWORDS.put("Mac OS", "Mac OS");
        OS_KEYWORDS.put("Android", "Android");
        OS_KEYWORDS.put("iOS", "iOS");
        OS_KEYWORDS.put("iPhone OS", "iOS");
        OS_KEYWORDS.put("Linux", "Linux");
        OS_KEYWORDS.put("Unix", "Unix");
        OS_KEYWORDS.put("BlackBerry", "BlackBerry OS");
        OS_KEYWORDS.put("BB10", "BlackBerry OS");
        OS_KEYWORDS.put("Windows Phone", "Windows Phone");
        OS_KEYWORDS.put("HarmonyOS", "HarmonyOS");
    }

    /**
     * Get User-Agent from HttpServletRequest and parse device information
     *
     * @param request HTTP request
     * @return Device information object
     */
    public static DeviceInfo getDeviceInfo(HttpServletRequest request) {
        if (request == null) {
            return new DeviceInfo();
        }

        String userAgent = request.getHeader("User-Agent");
        return parseUserAgent(userAgent);
    }

    /**
     * Parse User-Agent string
     *
     * @param userAgent User-Agent string
     * @return Device information object
     */
    public static DeviceInfo parseUserAgent(String userAgent) {
        DeviceInfo deviceInfo = new DeviceInfo();

        if (!StringUtils.hasLength(userAgent)) {
            return deviceInfo;
        }

        deviceInfo.setUserAgent(userAgent);
        deviceInfo.setMobile(isMobile(userAgent));

        // Extract device brand and model
        DeviceBrandModel deviceBrandModel = extractDeviceBrandModel(userAgent);
        deviceInfo.setDeviceBrand(deviceBrandModel.getBrand());
        deviceInfo.setDeviceModel(deviceBrandModel.getModel());

        deviceInfo.setOperatingSystem(extractBasicOperatingSystem(userAgent));

        return deviceInfo;
    }

    /**
     * Determine if it's a mobile device
     *
     * @param userAgent User-Agent string
     * @return Whether it's a mobile device
     */
    public static boolean isMobile(String userAgent) {
        if (!StringUtils.hasLength(userAgent)) {
            return false;
        }

        Matcher matcher = MOBILE_PATTERN.matcher(userAgent);
        return matcher.find();
    }

    /**
     * Extract device brand and model
     *
     * @param userAgent User-Agent string
     * @return Device brand and model object
     */
    public static DeviceBrandModel extractDeviceBrandModel(String userAgent) {
        if (!StringUtils.hasLength(userAgent)) {
            return new DeviceBrandModel("Unknown", "Unknown");
        }

        // Special handling for Apple devices
        if (userAgent.contains("iPhone") || userAgent.contains("iPad") || userAgent.contains("iPod")) {
            String deviceType = "iPhone";

            if (userAgent.contains("iPad")) {
                deviceType = "iPad";
            } else if (userAgent.contains("iPod")) {
                deviceType = "iPod";
            }

            String model = extractAppleModel(userAgent, deviceType);
            return new DeviceBrandModel("Apple", model);
        }

        // Only perform brand matching for Android devices
        if (userAgent.contains("Android")) {
            for (Map.Entry<String, Pattern> entry : BRAND_MODEL_PATTERNS.entrySet()) {
                String brand = entry.getKey();
                Pattern pattern = entry.getValue();
                Matcher matcher = pattern.matcher(userAgent);
                if (matcher.find()) {
                    String model = brand;
                    // Try to extract model
                    for (int i = 2; i <= matcher.groupCount(); i++) {
                        if (matcher.group(i) != null && !matcher.group(i).isEmpty()) {
                            String modelStr = matcher.group(i).trim();
                            modelStr = modelStr.replaceAll("(?i)Build/.*", "").trim();
                            modelStr = modelStr.replaceAll("\\s+", " ");
                            model = modelStr;
                            break;
                        }
                    }
                    return new DeviceBrandModel(brand, model);
                }
            }
            // If no specific brand matched, use general Android pattern
            Pattern androidPattern = ANDROID_NORMAL_PATTERNS.get("Android");
            if (androidPattern != null) {
                Matcher matcher = androidPattern.matcher(userAgent);
                if (matcher.find() && matcher.group(1) != null) {
                    String deviceInfo = matcher.group(1).trim();
                    // Further parse brand and model
                    DeviceBrandModel brandModel = parseAndroidDeviceInfo(deviceInfo);
                    return brandModel;
                }
            }
        }

        // Handle other mobile devices
        if (isMobile(userAgent)) {
            if (userAgent.contains("BlackBerry") || userAgent.contains("BB10")) {
                return new DeviceBrandModel("BlackBerry", "BlackBerry");
            }
            if (userAgent.contains("Windows Phone")) {
                return new DeviceBrandModel("Windows Phone", "Windows Phone");
            }
            if (userAgent.contains("Kindle")) {
                return new DeviceBrandModel("Amazon", "Kindle");
            }
            if (userAgent.contains("Silk")) {
                return new DeviceBrandModel("Amazon", "Fire Tablet");
            }
            return new DeviceBrandModel("Mobile", "Unknown");
        }

        // Desktop devices
        if (userAgent.contains("Windows")) {
            return new DeviceBrandModel("PC", "Windows PC");
        }
        if (userAgent.contains("Macintosh") || userAgent.contains("Mac OS")) {
            return new DeviceBrandModel("Mac", "Mac");
        }
        if (userAgent.contains("Linux")) {
            return new DeviceBrandModel("Linux PC", "Linux PC");
        }

        return new DeviceBrandModel("Unknown", "Unknown");
    }

    /**
     * Extract Apple device model
     *
     * @param userAgent  User-Agent string
     * @param deviceType Device type (iPhone/iPad/iPod)
     * @return Device model
     */
    private static String extractAppleModel(String userAgent, String deviceType) {
        // Method 3: Extract iOS version from CPU description
        Pattern cpuPattern = Pattern.compile("CPU " + deviceType + " OS (\\d+)_(\\d+)(?:_(\\d+))?");
        Matcher cpuMatcher = cpuPattern.matcher(userAgent);
        if (cpuMatcher.find()) {
            int majorVersion = Integer.parseInt(cpuMatcher.group(1));

            // Roughly determine iPhone model based on iOS version
            if (majorVersion >= 18) {
                return deviceType + " 16 or newer";
            } else if (majorVersion >= 17) {
                return deviceType + " 15";
            } else if (majorVersion >= 16) {
                return deviceType + " 14";
            } else if (majorVersion >= 15) {
                return deviceType + " 13";
            } else if (majorVersion >= 14) {
                return deviceType + " 12";
            } else if (majorVersion >= 13) {
                return deviceType + " 11";
            } else if (majorVersion >= 12) {
                return deviceType + " X/XR/XS";
            } else if (majorVersion >= 11) {
                return deviceType + " 8/X";
            } else if (majorVersion >= 10) {
                return deviceType + " 7";
            } else if (majorVersion >= 9) {
                return deviceType + " 6/6S";
            } else if (majorVersion >= 8) {
                return deviceType + " 6";
            } else if (majorVersion >= 7) {
                return deviceType + " 5S";
            } else if (majorVersion >= 6) {
                return deviceType + " 5";
            } else if (majorVersion >= 5) {
                return deviceType + " 4S";
            } else if (majorVersion >= 4) {
                return deviceType + " 4";
            } else if (majorVersion >= 3) {
                return deviceType + " 3GS";
            }
        }
        // Default return device type
        return deviceType;
    }

    /**
     * Extract basic operating system information (without version number)
     *
     * @param userAgent User-Agent string
     * @return Operating system name
     */
    public static String extractBasicOperatingSystem(String userAgent) {
        if (!StringUtils.hasLength(userAgent)) {
            return "Unknown";
        }

        // Special handling for iOS devices
        if (userAgent.contains("iPhone") || userAgent.contains("iPad") || userAgent.contains("iPod")) {
            return "iOS";
        }

        // Use mapping table to find operating system
        for (Map.Entry<String, String> entry : OS_KEYWORDS.entrySet()) {
            if (userAgent.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "Unknown";
    }

    /**
     * Parse Android device information, extract brand and model
     *
     * @param deviceInfo Device information string, e.g. "Coolpad Y82-520"
     * @return Brand and model object
     */
    private static DeviceBrandModel parseAndroidDeviceInfo(String deviceInfo) {
        if (deviceInfo == null || deviceInfo.isBlank()) {
            return new DeviceBrandModel("Android", "Unknown");
        }

        deviceInfo = deviceInfo.trim();

        // Try to separate brand and model from device information
        String[] parts = deviceInfo.split("\\s+", 2);
        if (parts.length >= 2) {
            // If there's space separation, first part as brand, second part as model
            return new DeviceBrandModel(parts[0], parts[1]);
        } else if (deviceInfo.contains("-") || deviceInfo.contains("_")) {
            // If there's hyphen or underscore, split by first separator
            String[] dashParts = deviceInfo.split("[-_]", 2);
            if (dashParts.length >= 2) {
                return new DeviceBrandModel(dashParts[0], dashParts[1]);
            }
        }

        // If cannot separate, use entire string as brand
        return new DeviceBrandModel(deviceInfo, "");
    }

    /**
     * Device brand and model data class
     */
    @Data
    public static class DeviceBrandModel {
        /**
         * Device brand
         */
        private String brand;

        /**
         * Device model
         */
        private String model;

        public DeviceBrandModel(String brand, String model) {
            this.brand = brand;
            this.model = model;
        }
    }

    /**
     * Device information data class
     */
    @Data
    public static class DeviceInfo {
        /**
         * Original User-Agent string
         */
        private String userAgent = "";

        /**
         * Whether it's a mobile device
         */
        private boolean mobile = false;

        /**
         * Device brand
         */
        private String deviceBrand = "Unknown";

        /**
         * Device model
         */
        private String deviceModel = "Unknown";

        /**
         * Operating system (without version number)
         */
        private String operatingSystem = "Unknown";

        @Override
        public String toString() {
            return String.format("{deviceBrand: %s, deviceModel: %s, operatingSystem: %s, mobile: %b}",
                    deviceBrand, deviceModel, operatingSystem, mobile);
        }
    }


    public static void main(String args[]) {

        String agent = "Mozilla/5.0 (Linux; Android 10; HUAWEI P30 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/89.0.4389.105 Mobile Safari/537.36";

        DeviceInfo deviceInfo = parseUserAgent(agent);
        System.out.println(deviceInfo.toString());

    }


} 