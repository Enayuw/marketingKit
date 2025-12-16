package com.marketingkit.common.utils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Sha256Util {
    private static Logger LOGGER = LoggerFactory.getLogger(Sha256Util.class);

    public Sha256Util() {
    }

    public static String getSHA256Encrypt(String str) {
        if (StringUtils.isNotBlank(str)) {
            String encodeStr = "";

            try {
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
                messageDigest.update(str.getBytes(StandardCharsets.UTF_8));
                encodeStr = byte2Hex(messageDigest.digest());
            } catch (NoSuchAlgorithmException var4) {
                LOGGER.error("sha256 error .", var4);
            }

            return encodeStr;
        } else {
            return "";
        }
    }

    private static String byte2Hex(byte[] bytes) {
        StringBuilder stringBuffer = new StringBuilder();
        String temp = null;

        for(int i = 0; i < bytes.length; ++i) {
            temp = Integer.toHexString(bytes[i] & 255);
            if (temp.length() == 1) {
                stringBuffer.append('0');
            }

            stringBuffer.append(temp);
        }

        return stringBuffer.toString();
    }
}
