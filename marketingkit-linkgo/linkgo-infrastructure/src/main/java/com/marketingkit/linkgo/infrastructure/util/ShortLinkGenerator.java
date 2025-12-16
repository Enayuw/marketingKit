package com.marketingkit.linkgo.infrastructure.util;

import cn.hutool.crypto.digest.MD5;
import org.springframework.stereotype.Component;


@Component
public class ShortLinkGenerator {
    
    /**
     * Generate short link code
     * Uses distributed ID generation algorithm to generate a unique ID, then performs base62 encoding
     * Supports both standard (7 chars) and long (10 chars) link types
     * 
     * @param salt Salt value for MD5 generation
     * @param linkLengthType Link length type (null/"standard" for 7 chars, "long" for 10 chars)
     * @return Generated short link code
     */
    public String generateShortLink(String salt, String linkLengthType) {
        // Use distributed ID generator to get unique ID
        long uniqueId = DistributedIdGenerator.nextId();
        
        // Determine length configuration based on linkLengthType
        boolean isLong = "long".equals(linkLengthType);
        int base62Length = isLong ? 7 : 6;
        int md5PrefixLength = isLong ? 3 : 1;
        
        // Convert ID to base62 encoding
        String base62Id = base62EncodeFixed(uniqueId, base62Length);
        
        // Generate MD5 prefix
        String md5Prefix = MD5.create().digestHex(base62Id + salt).substring(0, md5PrefixLength);

        return md5Prefix + base62Id;
    }

    /**
     * Generate short link code (standard length)
     * Convenience method for standard 7-character links
     * 
     * @param salt Salt value for MD5 generation
     * @return Generated short link code (7 characters)
     */
    public String generateShortLink(String salt) {
        return generateShortLink(salt, null);
    }

    /**
     * Generate fixed-length Base62 encoding
     * @param value Value to be encoded
     * @param length Expected encoding length
     * @return Fixed-length base62 encoded string
     */
    private String base62EncodeFixed(long value, int length) {
        final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        final int BASE = ALPHABET.length();
        
        // If value is too large, truncate to ensure encoding doesn't exceed specified length
        long maxValue = 1;
        for (int i = 0; i < length; i++) {
            maxValue *= BASE;
        }
        // For example: for length 3, max value is 62^3 - 1
        maxValue -= 1;
        
        // Truncate value
        value = value % maxValue;
        
        // Perform basic base62 encoding
        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            sb.append(ALPHABET.charAt((int) (value % BASE)));
            value /= BASE;
        }
        
        // Reverse string
        String encoded = sb.reverse().toString();
        
        // If length is insufficient, pad with '0' character at the front
        while (encoded.length() < length) {
            encoded = ALPHABET.charAt(0) + encoded;
        }
        
        return encoded;
    }

    /**
     * 2025/10/28 10:14
     * Generate short link code (custom length)
     * Allows specifying custom link length between 4-10 characters (inclusive)
     *
     * @param salt       Salt value for MD5 generation
     * @param linkLength Desired link length (4-10 chars)
     * @return Generated short link code (custom length)
     */
    public String generateShortLink(String salt, int linkLength) {
        // Use distributed ID generator to get unique ID
        long uniqueId = DistributedIdGenerator.nextId();
        // Determine length configuration based on linkLengthType
        int base62Length;
        int md5PrefixLength;
        if (linkLength == 10) {
            base62Length = 7;
            md5PrefixLength = 3;
        } else if (linkLength > 3 && linkLength < 10) {
            md5PrefixLength = 1;
            base62Length = linkLength - md5PrefixLength;
        } else {
            base62Length = 5;
            md5PrefixLength = 1;
        }
        // Convert ID to base62 encoding
        String base62Id = base62EncodeFixed(uniqueId, base62Length);
        // Generate MD5 prefix
        String md5Prefix = MD5.create().digestHex(base62Id + salt).substring(0, md5PrefixLength);
        return md5Prefix + base62Id;
    }
}
