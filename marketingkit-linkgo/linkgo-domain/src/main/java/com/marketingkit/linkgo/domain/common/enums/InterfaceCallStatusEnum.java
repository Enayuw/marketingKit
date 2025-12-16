package com.marketingkit.linkgo.domain.common.enums;

import lombok.Getter;

/**
 * Interface call status enumeration
 * Enumeration for interface call status
 *
 * @author allen.lee
 * @date 2025/9/18
 */
@Getter
public enum InterfaceCallStatusEnum {

    /**
     * Pending - request is being processed
     * Request is being processed
     */
    PENDING("PENDING", "Pending"),

    /**
     * Success - request completed successfully
     * Request completed successfully
     */
    SUCCESS("SUCCESS", "Success"),

    /**
     * Failed - request failed
     * Request failed
     */
    FAILED("FAILED", "Failed"),

    /**
     * Retry - request is being retried
     * Request is being retried
     */
    RETRY("RETRY", "Retry");

    InterfaceCallStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Status code
     */
    private final String code;

    /**
     * Status description
     */
    private final String desc;

    /**
     * Get enum by code
     *
     * @param code status code
     * @return InterfaceCallStatusEnum
     */
    public static InterfaceCallStatusEnum fromCode(String code) {
        if (code == null || code.isBlank()) {
            return PENDING;
        }
        for (InterfaceCallStatusEnum status : InterfaceCallStatusEnum.values()) {
            if (status.getCode().equalsIgnoreCase(code)) {
                return status;
            }
        }
        return PENDING;
    }

    /**
     * Check if status is success
     *
     * @param code status code
     * @return true if success
     */
    public static boolean isSuccess(String code) {
        return SUCCESS.equals(fromCode(code));
    }

    /**
     * Check if status is failed
     *
     * @param code status code
     * @return true if failed
     */
    public static boolean isFailed(String code) {
        return FAILED.equals(fromCode(code));
    }

    /**
     * Check if status is pending
     *
     * @param code status code
     * @return true if pending
     */
    public static boolean isPending(String code) {
        return PENDING.equals(fromCode(code));
    }
}
