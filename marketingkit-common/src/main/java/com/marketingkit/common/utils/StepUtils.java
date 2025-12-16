package com.marketingkit.common.utils;

/**
 * @Author: Sherlock
 * @Date: 2025-10-25
 */
public class StepUtils {
//    public static final Integer[] callBackStep = new Integer[]{0,0,0,0,0,0,0};
    public static final Integer[] callBackStep = new Integer[]{0,2,8,24,64,160,384};

    public static final int getStep(Integer retryAttempt){
        return callBackStep[retryAttempt];
    }

}
