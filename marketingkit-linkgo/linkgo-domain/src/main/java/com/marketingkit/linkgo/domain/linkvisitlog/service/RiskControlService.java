package com.marketingkit.linkgo.domain.linkvisitlog.service;

import com.marketingkit.linkgo.domain.linkvisitlog.service.model.DeviceInfo;
import com.marketingkit.linkgo.domain.linkvisitlog.service.model.RiskAssessmentResult;

/**
 * Risk Control Domain Service
 * Responsible for assessing device access risk based on business rules
 * @author allen.lee
 * @date 2025/10/27
 */
public interface RiskControlService {
    
    /**
     * Assess device access risk based on device information
     * Implements 6 risk control rules:
     * 1. OS Abnormal: Cloud/Google Cloud/Unknown/Linux/Ubuntu
     * 2. Device Type Abnormal: Bot/Unknown
     * 3. Device Brand Abnormal: Apache/Curl/GO/DingTalkBot/Python
     * 4. Desktop OS Mismatch: Desktop with non-Windows/Mac OS and Unknown brand
     * 5. Browser Name Abnormal: Apache-HttpClient/Curl/Unknown
     * 6. Browser Keywords: Contains Bot/Robot/Go/Python
     * 
     * @param deviceInfo Device information to assess
     * @return Risk assessment result
     */
    RiskAssessmentResult assessRisk(DeviceInfo deviceInfo);
}

