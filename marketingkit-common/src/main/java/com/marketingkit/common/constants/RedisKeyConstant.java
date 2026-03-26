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

    /**
     * IpInfo rate limit disabled flag. Key exists = disabled, key expired = enabled.
     */
    public static final String IPINFO_RATE_LIMIT_DISABLED = PREFIX.concat("location:ipInfo:rate:limit:disabled");

    /**
     * Daily LLM segment code for geo location query, expires at next day.
     */
    public static final String LOCATION_LLM_SEGMENT_CODE = PREFIX.concat("location:llm:segment:code");

    /**
     * Distributed lock key for creating daily LLM segment code.
     */
    public static final String LOCATION_LLM_SEGMENT_CODE_LOCK = PREFIX.concat("location:llm:segment:code:lock");

}
