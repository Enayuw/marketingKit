package com.marketingkit.linkgo.domain.linkvisitlog.service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Device Information - Domain Value Object
 * Encapsulates parsed device information from User-Agent
 * @author allen.lee
 * @date 2025/10/27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceInfo {
    
    /**
     * Browser name
     */
    private String browserName;
    
    /**
     * Browser version
     */
    private String browserVersion;
    
    /**
     * Operating system name
     */
    private String osName;
    
    /**
     * Operating system version
     */
    private String osVersion;
    
    /**
     * Device type (Mobile, Desktop, Tablet, etc.)
     */
    private String deviceType;
    
    /**
     * Device brand
     */
    private String deviceBrand;
    
    /**
     * Device model
     */
    private String deviceModel;

}

