package com.marketingkit.common.exception;

import com.marketingkit.common.enums.ServiceResultEnum;
import lombok.Getter;

/**
 * Business exception class
 */
@Getter
public class BusinessException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Error code
     */
    private final String code;
    
    /**
     * Error message
     */
    private final String message;
    
    public BusinessException(String message) {
        this.code = "500";
        this.message = message;
    }
    
    public BusinessException(String code, String message) {
        this.code = code;
        this.message = message;
    }
    public BusinessException(ServiceResultEnum resultEnum) {
        this.code = resultEnum.getCode();
        this.message = resultEnum.getMessage();
    }
    
    public BusinessException(BaseErrorCode errorCode) {
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }
} 