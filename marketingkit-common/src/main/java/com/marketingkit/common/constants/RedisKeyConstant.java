package com.marketingkit.common.constants;

public class RedisKeyConstant {
    /**
     * Short link redis prefix
     */
    public static final String PREFIX  = "marketing:linkgo:";

    /**
     * Transfer rule code
     */
    public static final String TRANSFER_CODE = PREFIX.concat("transferrule:code");

    /**
     * Rule group create rule
     */
    public static final String RULE_GROUP_CREATE_RULE = PREFIX.concat("ruleGroup:create:rule");

    /**
     * Location Transfer Rule
     */
    public static final String LOCATION_TRANSFER_RULE = PREFIX.concat("location:transfer:rule");

}
