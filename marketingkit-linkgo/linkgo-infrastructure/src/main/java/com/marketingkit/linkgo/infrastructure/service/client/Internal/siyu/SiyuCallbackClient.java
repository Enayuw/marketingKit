package com.marketingkit.linkgo.infrastructure.service.client.Internal.siyu;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.marketingkit.linkgo.domain.common.enums.InterfaceCallStatusEnum;
import com.marketingkit.linkgo.infrastructure.db.po.InterfaceCallLogPO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkVisitLogPO;
import com.marketingkit.linkgo.infrastructure.db.mapper.InterfaceCallLogMapper;
import com.marketingkit.linkgo.infrastructure.service.client.HttpClientUtil;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import jodd.util.StringUtil;
import org.springframework.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Siyu callback client for handling short link visit callbacks
 * Reference BioclooClient implementation
 * 
 * @author allen.lee
 * @date 2025/9/17
 */
@Slf4j
@Service
public class SiyuCallbackClient {

    @Resource
    private HttpClientUtil httpClientUtil;

    @Resource
    private InterfaceCallLogMapper interfaceCallLogMapper;

    private final static String TITLE = "[Siyu Callback]";

    /**
     * Execute callback for short link visit with specified callback URL and mock support
     * 
     * @param visitLog visit log data
     * @param targetCallbackUrl target callback URL
     * @param mockInfo mock information (format: "MOCK_ENABLED:SCENARIO" or null for normal mode)
     * @return Result callback result
     */
    public Result<String> executeCallback(ShortLinkVisitLogPO visitLog, String targetCallbackUrl, String mockInfo) {
        int retryAttempt = 0;
        if (!StringUtils.hasText(targetCallbackUrl)) {
            log.warn(TITLE + "Target callback URL is empty, skipping callback reqId={}", visitLog.getReqId());
            return new Result<String>().setCode(ResultCode.INTERNAL_SERVER_ERROR.getValue()).setMessage("Target callback URL is empty");
        }

        Map<String, Object> callbackData = buildCallbackData(visitLog);
        String jsonData = JSON.toJSONString(callbackData);

        InterfaceCallLogPO callbackLog = createCallbackLog(visitLog, jsonData, targetCallbackUrl, retryAttempt);

        long startTime = System.currentTimeMillis();

        try {
            // Check if mock is enabled
            if (StringUtil.isNotBlank(mockInfo) && mockInfo.startsWith("MOCK_ENABLED:")) {
                String mockScenario = mockInfo.substring("MOCK_ENABLED:".length());
                log.warn(TITLE + "Mock mode enabled, simulating scenario '{}' for reqId={}", mockScenario, visitLog.getReqId());
                return simulateMockScenario(visitLog, callbackLog, mockScenario, startTime);
            }

            // Normal callback execution
            HashMap<String, String> resMap = httpClientUtil.sendPostRequest(jsonData, targetCallbackUrl);

            long duration = System.currentTimeMillis() - startTime;
            String httpCode = resMap.get("httpcode");
            String content = resMap.get("content");

            updateCallbackLog(callbackLog, httpCode, content, duration, null);

            Result<String> result = parseCallbackResponse(resMap, content);
            
            if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
                interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                        InterfaceCallStatusEnum.SUCCESS.getCode(), null);
            } else {
                interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                        InterfaceCallStatusEnum.FAILED.getCode(), result.getMessage());
                log.warn(TITLE + "Callback failed, reqId={}, error={}", visitLog.getReqId(), result.getMessage());
            }

            return result;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorMessage = "Callback exception: " + e.getMessage();

            log.error(TITLE + "Callback exception, reqId={}, duration={}ms, error={}",
                    visitLog.getReqId(), duration, e.getMessage(), e);

            updateCallbackLog(callbackLog, null, null, duration, errorMessage);
            interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                    InterfaceCallStatusEnum.FAILED.getCode(), errorMessage);

            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(errorMessage);
        }
    }

    /**
     * Build callback data
     */
    private Map<String, Object> buildCallbackData(ShortLinkVisitLogPO visitLog) {
        Map<String, Object> callbackData = new HashMap<>();
        callbackData.put("reqId", visitLog.getReqId());
        callbackData.put("shortUrl", visitLog.getShortUrl());
        callbackData.put("targetKey", visitLog.getTargetKey());
        callbackData.put("linkRuleCode", visitLog.getLinkRuleCode());
        callbackData.put("apiCode", visitLog.getApiCode());
        callbackData.put("visitTime", visitLog.getVisitTime());
        callbackData.put("userIp", visitLog.getIp());
        callbackData.put("userAgent", visitLog.getUaAgent());
        callbackData.put("status", visitLog.getStatus());
        callbackData.put("smsTemplate", visitLog.getSmsTemplate());
        return callbackData;
    }

    /**
     * Create callback logging
     */
    private InterfaceCallLogPO createCallbackLog(ShortLinkVisitLogPO visitLog, String requestParam, 
                                                String targetCallbackUrl, int retryAttempt) {
        InterfaceCallLogPO callbackLog = new InterfaceCallLogPO();
        callbackLog.setReqId(visitLog.getReqId());
        callbackLog.setUrl(targetCallbackUrl);
        callbackLog.setRequestParam(requestParam);
        callbackLog.setStatus(InterfaceCallStatusEnum.PENDING.getCode());
        callbackLog.setRetryAttempt(retryAttempt);
        callbackLog.setCreateTime(new Date());
        callbackLog.setUpdateTime(new Date());
        
        try {
            interfaceCallLogMapper.insert(callbackLog);
        } catch (Exception e) {
            log.warn(TITLE + "Failed to create callback log, reqId={}, error={}", visitLog.getReqId(), e.getMessage());
        }
        
        return callbackLog;
    }

    /**
     * Update callback log
     */
    private void updateCallbackLog(InterfaceCallLogPO callbackLog, String httpCode, String content, 
                                  Long duration, String errorMessage) {
        try {
            callbackLog.setHttpCode(httpCode != null ? Integer.parseInt(httpCode) : null);
            callbackLog.setResponseContent(content);
            callbackLog.setDuration(duration);
            callbackLog.setErrorMessage(errorMessage);
            callbackLog.setUpdateTime(new Date());
            
            interfaceCallLogMapper.updateByReqIdAndRetryAttempt(callbackLog);
        } catch (Exception e) {
            log.warn(TITLE + "Failed to update callback log, reqId={}, error={}", 
                    callbackLog.getReqId(), e.getMessage());
        }
    }

    /**
     * parse callback response
     */
    private Result<String> parseCallbackResponse(HashMap<String, String> resMap, String content) {
        String httpCode = resMap.get("httpcode");

        // HTTP status code 200 indicates that the call is successful
        if ("200".equals(httpCode)) {
            try {
                // Try to parse the response JSON
                if (StringUtils.hasText(content)) {
                    JSONObject responseJson = JSONObject.parseObject(content);
                    String code = responseJson.getString("code");

                    // Business logic is successful
                    if ("000000".equals(code) || "0".equals(code)) {
                        return new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setMessage("Callback successful");
                    } else {
                        String message = responseJson.getString("message");
                        return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("Business error: " + message);
                    }
                } else {
                    // No response content but HTTP status 200 is considered successful
                    return new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setMessage("Callback successful (empty response)");
                }
            } catch (Exception e) {
                // JSON parsing failed but HTTP status 200 is considered successful
                return new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setMessage("Callback successful (non-JSON response)");
            }
        } else {
            // HTTP status code is not 200, it is considered as a failure
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("HTTP error: " + httpCode + ", response: " + content);
        }
    }

    /**
     * Execute callback for retry job with specific retry attempt
     * 
     * @param visitLog visit log data
     * @param targetCallbackUrl target callback URL
     * @param retryAttempt retry attempt number
     * @return Result callback result
     */
    public Result<String> executeCallbackWithRetry(ShortLinkVisitLogPO visitLog, String targetCallbackUrl, String mockInfo, int retryAttempt) {
        if (!StringUtils.hasText(targetCallbackUrl)) {
            log.warn(TITLE + "Target callback URL is empty, skipping callback reqId={}", visitLog.getReqId());
            return new Result<String>().setCode(ResultCode.INTERNAL_SERVER_ERROR.getValue()).setMessage("Target callback URL is empty");
        }

        Map<String, Object> callbackData = buildCallbackData(visitLog);
        String jsonData = JSON.toJSONString(callbackData);
        
        InterfaceCallLogPO callbackLog = createCallbackLog(visitLog, jsonData, targetCallbackUrl, retryAttempt);
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Check if mock is enabled
            if (StringUtil.isNotBlank(mockInfo) && mockInfo.startsWith("MOCK_ENABLED:")) {
                String mockScenario = mockInfo.substring("MOCK_ENABLED:".length());
                log.warn(TITLE + "Mock mode enabled, simulating scenario '{}' for reqId={}", mockScenario, visitLog.getReqId());
                return simulateMockScenario(visitLog, callbackLog, mockScenario, startTime);
            }

            // Normal callback execution
            HashMap<String, String> resMap = httpClientUtil.sendPostRequest(jsonData, targetCallbackUrl);
            
            long duration = System.currentTimeMillis() - startTime;
            String httpCode = resMap.get("httpcode");
            String content = resMap.get("content");

            updateCallbackLog(callbackLog, httpCode, content, duration, null);
            
            Result<String> result = parseCallbackResponse(resMap, content);
            
            if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
                interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                        InterfaceCallStatusEnum.SUCCESS.getCode(), null);
            } else {
                interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                        InterfaceCallStatusEnum.FAILED.getCode(), result.getMessage());
                log.warn(TITLE + "Callback failed, reqId={}, error={}", visitLog.getReqId(), result.getMessage());
            }
            
            return result;
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            String errorMessage = "Callback exception: " + e.getMessage();
            
            log.error(TITLE + "Callback exception, reqId={}, duration={}ms, error={}",
                    visitLog.getReqId(), duration, e.getMessage(), e);
            
            updateCallbackLog(callbackLog, null, null, duration, errorMessage);
            interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                    InterfaceCallStatusEnum.FAILED.getCode(), errorMessage);
            
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(errorMessage);
        }
    }

    /**
     * Simulate timeout by sleeping for specified duration
     */
    private void simulateTimeout(int timeoutSeconds) {
        try {
            Thread.sleep(timeoutSeconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Simulate mock scenarios for testing callback behavior
     */
    private Result<String> simulateMockScenario(ShortLinkVisitLogPO visitLog, InterfaceCallLogPO callbackLog, 
                                               String mockScenario, long startTime) {
        log.warn(TITLE + "MOCK MODE: Simulating scenario '{}' for reqId={}", mockScenario, visitLog.getReqId());
        
        try {
            switch (mockScenario.toUpperCase()) {
                case "SERVICE_UNAVAILABLE":
                    // Simulate service unavailable - will be logged as FAILED
                    long duration1 = System.currentTimeMillis() - startTime;
                    String errorMsg = "Mock: Service temporarily unavailable";
                    updateCallbackLog(callbackLog, "500", errorMsg, duration1, errorMsg);
                    interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                            InterfaceCallStatusEnum.FAILED.getCode(), errorMsg);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(errorMsg);
                    
                case "TIMEOUT":
                    // Simulate timeout (10 seconds)
                    simulateTimeout(10);
                    long duration2 = System.currentTimeMillis() - startTime;
                    String timeoutMsg = "Mock: Request timeout";
                    updateCallbackLog(callbackLog, "408", timeoutMsg, duration2, timeoutMsg);
                    interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                            InterfaceCallStatusEnum.FAILED.getCode(), timeoutMsg);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(timeoutMsg);
                    
                case "INVALID_RESPONSE":
                    // Simulate invalid response
                    long duration3 = System.currentTimeMillis() - startTime;
                    String invalidMsg = "Mock: Invalid response format";
                    updateCallbackLog(callbackLog, "400", invalidMsg, duration3, invalidMsg);
                    interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                            InterfaceCallStatusEnum.FAILED.getCode(), invalidMsg);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(invalidMsg);
                    
                case "NETWORK_ERROR":
                    // Simulate network error
                    long duration4 = System.currentTimeMillis() - startTime;
                    String networkMsg = "Mock: Network connection failed";
                    updateCallbackLog(callbackLog, null, null, duration4, networkMsg);
                    interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                            InterfaceCallStatusEnum.FAILED.getCode(), networkMsg);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(networkMsg);
                    
                case "EMPTY_URL":
                    // Simulate empty URL response - technically success but invalid data
                    long duration5 = System.currentTimeMillis() - startTime;
                    String emptyMsg = "Mock: Empty response received";
                    updateCallbackLog(callbackLog, "200", "", duration5, emptyMsg);
                    interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                            InterfaceCallStatusEnum.FAILED.getCode(), emptyMsg);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(emptyMsg);
                    
                case "MALFORMED_URL":
                    // Simulate malformed URL response
                    long duration6 = System.currentTimeMillis() - startTime;
                    String malformedMsg = "Mock: Malformed response data";
                    updateCallbackLog(callbackLog, "200", "invalid-format-data", duration6, malformedMsg);
                    interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                            InterfaceCallStatusEnum.FAILED.getCode(), malformedMsg);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(malformedMsg);
                    
                default:
                    log.warn(TITLE + "Unknown mock scenario: {}, falling back to SERVICE_UNAVAILABLE", mockScenario);
                    long durationDefault = System.currentTimeMillis() - startTime;
                    String defaultMsg = "Mock: Unknown scenario - service unavailable";
                    updateCallbackLog(callbackLog, "500", defaultMsg, durationDefault, defaultMsg);
                    interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                            InterfaceCallStatusEnum.FAILED.getCode(), defaultMsg);
                    return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(defaultMsg);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error(TITLE + "Mock scenario execution failed, reqId={}, scenario={}, error={}", 
                     visitLog.getReqId(), mockScenario, e.getMessage(), e);
            long duration = System.currentTimeMillis() - startTime;
            String errorMsg = "Mock execution failed: " + e.getMessage();
            updateCallbackLog(callbackLog, null, null, duration, errorMsg);
            interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                    InterfaceCallStatusEnum.FAILED.getCode(), errorMsg);
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(errorMsg);
        }
    }

}