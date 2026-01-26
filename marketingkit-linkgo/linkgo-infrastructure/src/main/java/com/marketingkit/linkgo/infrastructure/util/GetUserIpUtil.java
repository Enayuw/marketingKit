package com.marketingkit.linkgo.infrastructure.util;

import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;

@Slf4j
public class GetUserIpUtil {
    private static final String SEPARATOR = ",";
    private static final String UNKNOWN = "unknown";
    private static final String LOCALHOST = "127.0.0.1";

    public static String getUserIp(HttpServletRequest request) {
        String ipAddress = null;
        // test model
        ipAddress = request.getHeader("TEST-IP");
        // Priority to get X-Forwarded-For header information
        if (!StringUtils.hasLength(ipAddress)) {
            ipAddress = request.getHeader("X-Forwarded-For");
        }
        if (!StringUtils.hasLength(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (!StringUtils.hasLength(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (!StringUtils.hasLength(ipAddress)) {
            ipAddress = request.getHeader("HTTP_CLIENT_IP");
        }
        if (!StringUtils.hasLength(ipAddress)) {
            ipAddress = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (!StringUtils.hasLength(ipAddress) || UNKNOWN.equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
            if (LOCALHOST.equals(ipAddress)) {
                // Get IP configured on local machine based on network card
                try {
                    InetAddress inet = InetAddress.getLocalHost();
                    ipAddress = inet.getHostAddress();
                } catch (UnknownHostException e) {
                    log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                            "Failed to get IP address! Error message: " + e.getMessage()), e);
                }
            }
        }
        // For cases passing through multiple proxies, the first IP is the client's real IP, multiple IPs are separated by ','
        if (!StringUtils.isEmpty(ipAddress) && ipAddress.contains(SEPARATOR)) {
            ipAddress = ipAddress.split(SEPARATOR)[0];
        }
        return ipAddress;
    }
} 