package com.marketingkit.common.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.List;

public class AlertLog {
    public static final String LEVEL_WARN = "WARN";
    public static final String LEVEL_ERROR = "ERROR";
    public static final String LEVEL_FATAL = "FATAL";
    public static final String EMPTY = "";

    public AlertLog() {
    }

    public static String buildWarnMessage(short errorCode) {
        return buildMessage("WARN", String.valueOf(errorCode), "", "");
    }


    public static String buildWarnMessage(short errorCode, String msg) {
        return buildMessage("WARN", String.valueOf(errorCode), msg, "");
    }

    public static String buildErrorMessage(short errorCode) {
        return buildMessage("ERROR", String.valueOf(errorCode), "", "");
    }

    public static String buildErrorMessage(short errorCode, String msg) {
        return buildMessage("ERROR", String.valueOf(errorCode), msg, "");
    }


    public static String buildFatalMessage(short errorCode) {
        return buildMessage("FATAL", String.valueOf(errorCode), "", "");
    }

    public static String buildFatalMessage(short errorCode, String msg) {
        return buildMessage("FATAL", String.valueOf(errorCode), msg, "");
    }


    public static String buildWarnMessage(String errorCode, String msg) {
        return buildMessage("WARN", errorCode, msg, "");
    }

    public static String buildWarnMessage(String errorCode, String msg, String subject) {
        return buildMessage("WARN", errorCode, msg, subject);
    }

    public static String buildWarnMessage(String errorCode, String msg, List<String> mails, List<String> phones, List<String> casNames) {
        JSONObject receiver = buildReceiver(mails, phones, casNames);
        return buildMessage("WARN", errorCode, msg, receiver);
    }

    public static String buildWarnMessage(String errorCode, String msg, String subject, List<String> mails, List<String> phones, List<String> casNames) {
        JSONObject receiver = buildReceiver(mails, phones, casNames);
        return buildMessage("WARN", errorCode, msg, subject, receiver);
    }

    public static String buildErrorMessage(String errorCode, String msg) {
        return buildMessage("ERROR", errorCode, msg, "");
    }

    public static String buildErrorMessage(String errorCode, String msg, String subject) {
        return buildMessage("ERROR", errorCode, msg, subject);
    }

    public static String buildErrorMessage(String errorCode, String msg, List<String> mails, List<String> phones, List<String> casNames) {
        return buildMessage("ERROR", errorCode, msg, buildReceiver(mails, phones, casNames));
    }

    public static String buildErrorMessage(String errorCode, String msg, String subject, List<String> mails, List<String> phones, List<String> casNames) {
        return buildMessage("ERROR", errorCode, msg, subject, buildReceiver(mails, phones, casNames));
    }

    public static String buildFatalMessage(String errorCode, String msg) {
        return buildMessage("FATAL", errorCode, msg, "");
    }

    public static String buildFatalMessage(String errorCode, String msg, String subject) {
        return buildMessage("FATAL", errorCode, msg, subject);
    }

    public static String buildFatalMessage(String errorCode, String msg, List<String> mails, List<String> phones, List<String> casNames) {
        return buildMessage("FATAL", errorCode, msg, buildReceiver(mails, phones, casNames));
    }

    public static String buildFatalMessage(String errorCode, String msg, String subject, List<String> mails, List<String> phones, List<String> casNames) {
        return buildMessage("FATAL", errorCode, msg, subject, buildReceiver(mails, phones, casNames));
    }

    private static JSONObject buildReceiver(List<String> mails, List<String> phones, List<String> casNames) {
        if (mails != null && phones != null && casNames != null) {
            JSONObject receiver = new JSONObject();
            receiver.put("mails", JSONArray.toJSON(mails));
            receiver.put("phones", JSONArray.toJSON(phones));
            receiver.put("casNames", JSONArray.toJSON(casNames));
            return receiver;
        } else {
            throw new IllegalArgumentException("mails、phones、casNames cannot be null");
        }
    }

    protected static String buildMessage(String level, String errorCode, String msg, JSONObject receivers) {
        return buildMessage(level, errorCode, msg, "", receivers);
    }

    protected static String buildMessage(String level, String errorCode, String msg, String subject) {
        return buildMessage(level, errorCode, msg, subject, (JSONObject)null);
    }

    protected static String buildMessage(String level, String errorCode, String msg, String subject, JSONObject receivers) {
        if (errorCode != null && errorCode.length() <= 30) {
            if (subject != null && !"".equals(subject.trim())) {
                return receivers == null ? String.format("ALERT_LEVEL:%s ERROR_CODE:%s SUBJECT:%s MESSAGE:%s", level, errorCode, subject, msg != null ? msg : "") : String.format("ALERT_LEVEL:%s ERROR_CODE:%s SUBJECT:%s RECEIVER:%s MESSAGE:%s", level, errorCode, subject, receivers.toJSONString(), msg != null ? msg : "");
            } else {
                return receivers != null ? String.format("ALERT_LEVEL:%s ERROR_CODE:%s RECEIVER:%s MESSAGE:%s", level, errorCode, receivers.toJSONString(), msg != null ? msg : "") : String.format("ALERT_LEVEL:%s ERROR_CODE:%s MESSAGE:%s", level, errorCode, msg != null ? msg : "");
            }
        } else {
            throw new IllegalArgumentException("Exceeds length limit (30 characters)");
        }
    }
}
