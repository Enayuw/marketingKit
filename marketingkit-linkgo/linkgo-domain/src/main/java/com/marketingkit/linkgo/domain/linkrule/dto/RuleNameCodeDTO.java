package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;

/**
 * Rule Name and Code DTOs
 */
@Data
public class RuleNameCodeDTO {
    
    /**
     * Rule Name
     */
    private String linkRuleName;
    
    /**
     * Rule Code
     */
    private String linkRuleCode;
} 