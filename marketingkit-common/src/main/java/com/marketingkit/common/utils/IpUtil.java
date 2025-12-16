package com.marketingkit.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * IP utility
 *
 * @Author linquan.guo
 * @CreateDate 2021/11/3 15:13
 * @UpdateUser linquan.guo
 * @UpdateDate 2021/11/3 15:13
 * @UpdateRemark Modification content
 * @Version 1.0
 */
@Slf4j
public class IpUtil {
    /**
     * Default unknown
     */
    private static final String BASE_UNKNOWN = "unknown";

    /**
     * Get IP
     *
     * @param
     * @return
     */
    public static String getHostName() {
        String hostName = BASE_UNKNOWN;
        try {
            hostName = InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            log.warn("ipcontext", e);
        }
        log.debug("HostName:{}", hostName);
        return hostName;
    }
}