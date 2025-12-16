package com.marketingkit.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Marketing platform alarm send code enum class
 *
 */
@Getter
@AllArgsConstructor
public enum AlarmSendCodeEnum {

    // Third-party interface error, alarm cycle and alarm count, 64000
    INTERFACE_ERROR("64000", "Third-party interface error"),

    // RocketMQ consumption exception
    ROCKETMQ_CONSUMER_ERROR("76000", "RocketMQ consumption exception"),

    // Insurance business exception, immediate push
    BAOXIAN_SERVICEERROR("6029001", "Insurance business exception"),

    // Short link business exception, immediate push
    SHORTLINK_SERVICEERROR("6044001", "Short link business exception"),

    // Short link interface exception, immediate push
    SHORTLINK_INTERFACEERROR("6044002", "Short link interface exception"),

    // Marketing Analytics business exception, immediate push
    MARKETINGANALYTICS_SERVICEERROR("6045001", "Marketing Analytics business exception"),
    ;

    /**
     * 2022/10/28 17:30 Send code
     */
    private final String code;

    /**
     * 2022/10/28 17:30 Message
     */
    private final String message;

}
