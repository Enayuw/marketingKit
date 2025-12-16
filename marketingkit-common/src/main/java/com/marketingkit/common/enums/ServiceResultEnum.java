package com.marketingkit.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Marketing platform frontend interaction
 *
 * @dateTime 2025/04/10
 */
@Getter
@AllArgsConstructor
public enum ServiceResultEnum {

    // 0x access success
    SUCCESS("000000", "Success"),
    UNKNOWN_ERROR("500000", "Unknown error encountered, please try again later"),
    PARAM_ERROR("500001", "Parameter error, please check parameters"),
    BUSINESS_ERROR("500002", "Business error, please check business logic"),
    NO_GROUP_RESOURCE_CREATED("500003", "No resources allocated"),
    NO_RESOURCES_ALLOCATED("500004", "No resources allocated"),
    NOT_VALID_PERIOD("500005", "Not valid period"),
    NO_DOMAIN_CONFIG("500006", "No domain config"),
    ;

    /**
     * 2021/9/1 10:33 status code
     */
    private final String code;

    /**
     * 2021/9/1 10:33 message
     */
    private final String message;

}
