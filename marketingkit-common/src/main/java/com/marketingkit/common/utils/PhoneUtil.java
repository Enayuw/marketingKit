package com.marketingkit.common.utils;

public class PhoneUtil {

    /**
     * Mask phone number for privacy protection
     * Replace the middle 4 digits with asterisks, format: 138****8888
     * 
     * @param phoneNumber original phone number
     * @return masked phone number
     */
    public static String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != 11) {
            // If input is invalid, return original value
            return phoneNumber;
        }
        
        // Keep first 3 digits and last 4 digits, replace middle 4 digits with asterisks
        return phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(7);
    }

}
