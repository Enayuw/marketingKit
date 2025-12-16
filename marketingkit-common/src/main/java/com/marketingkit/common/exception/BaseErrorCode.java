package com.marketingkit.common.exception;

/**
 * Base error code interface
 */
public interface BaseErrorCode {
    
    /**
     * Get error code
     *
     * @return error code
     */
    String getCode();
    
    /**
     * Get error message
     *
     * @return error message
     */
    String getMessage();
} 