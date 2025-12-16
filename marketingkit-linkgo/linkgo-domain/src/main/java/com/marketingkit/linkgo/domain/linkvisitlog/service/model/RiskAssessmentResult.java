package com.marketingkit.linkgo.domain.linkvisitlog.service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Risk Assessment Result - Domain Value Object
 * Represents the result of device risk control analysis
 * @author allen.lee
 * @date 2025/10/27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessmentResult {
    
    /**
     * Whether the access is abnormal
     */
    private boolean abnormal;
    
    /**
     * Abnormal type code (e.g., OS_ABNORMAL, DEVICE_TYPE_ABNORMAL)
     */
    private String abnormalType;
    
    /**
     * Abnormal reason description
     */
    private String abnormalReason;
    
    /**
     * Create a normal (non-abnormal) result
     */
    public static RiskAssessmentResult normal() {
        return RiskAssessmentResult.builder()
                .abnormal(false)
                .build();
    }
    
    /**
     * Create an abnormal result
     */
    public static RiskAssessmentResult abnormal(String abnormalType, String abnormalReason) {
        return RiskAssessmentResult.builder()
                .abnormal(true)
                .abnormalType(abnormalType)
                .abnormalReason(abnormalReason)
                .build();
    }
}

