package com.marketingkit.linkgo.infrastructure.service.client.Internal.step;

import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.common.utils.DateTimeUtil;
import com.marketingkit.common.utils.StepUtils;
import com.marketingkit.linkgo.domain.common.enums.InterfaceCallStatusEnum;
import com.marketingkit.linkgo.domain.linkrule.vo.CustomerInterfaceConfigVO;
import com.marketingkit.linkgo.infrastructure.db.mapper.InterfaceCallLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.InterfaceCallLogPO;
import com.marketingkit.linkgo.infrastructure.service.client.HttpClientUtil;
import com.marketingkit.linkgo.infrastructure.service.http.HttpProxyClient;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static com.marketingkit.common.utils.StepUtils.callBackStep;

/**
 * Step callback client for handling short link visit callbacks
 *
 * @author allen.lee
 * @date 2025/9/17
 */
@Slf4j
@Service
public class StepCallbackClient {

    @Resource
    private HttpClientUtil httpClientUtil;

    @Resource
    private HttpProxyClient httpProxyClient;

    @Resource
    private InterfaceCallLogMapper interfaceCallLogMapper;

    private final static String TITLE = "[StepCallbackClient]";

    /**
     * Execute callback for short link visit with specified callback URL and mock support
     * 
     * @param config config
     * @param pendingCallbackList pending callback list
     * @param successCount successCount
     * @param failCount failCount
     * @param now now
     * @return Result callback result
     */
    public void executeCallback(CustomerInterfaceConfigVO config
            , List<InterfaceCallLogPO> pendingCallbackList
            , AtomicLong successCount
            , AtomicLong failCount
            , LocalDateTime now) {
        long startTime = System.currentTimeMillis();
        String callbackUrl = config.getCallbackUrl();
        String mockInfo = config.getMockScenario();
        Integer enableMock = config.getEnableMock();
        for (InterfaceCallLogPO callbackLog : pendingCallbackList) {
            boolean successFlag = false;
            String httpCode = null;
            String content = null;
            Date updateTime = callbackLog.getUpdateTime();
            Integer retryAttempt1 = callbackLog.getRetryAttempt();
            Boolean beforeMin = DateTimeUtil.isBeforeMin(now, updateTime, StepUtils.getStep(retryAttempt1));
            if(beforeMin){
                continue;
            }
            try {
                // Check if mock is enabled
                if (1 == enableMock && StringUtil.isNotBlank(mockInfo) && mockInfo.startsWith("MOCK_ENABLED:")) {
                    String mockScenario = mockInfo.substring("MOCK_ENABLED:".length());
                    successCount.incrementAndGet();
                    log.warn(TITLE + "Mock mode enabled, simulating scenario '{}'", mockScenario);
                    simulateMockScenario(callbackLog, mockScenario, startTime);
                    return ;
                }
                String requestParam = callbackLog.getRequestParam();
                long callStartTime = System.currentTimeMillis();
                
                // Normal callback execution - choose client based on isProxy configuration
                HashMap<String, String> resMap;
                Integer isProxy = config.getIsProxy();
                if (isProxy != null && isProxy == 1) {
                    // Use proxy client
                    log.info(TITLE + "Using proxy client for callback, reqId={}, url={}", callbackLog.getReqId(), callbackUrl);
                    resMap = httpProxyClient.sendPostRequestWithProxy(requestParam, callbackUrl, true);
                } else {
                    // Use normal client without proxy
                    log.info(TITLE + "Using normal client for callback, reqId={}, url={}", callbackLog.getReqId(), callbackUrl);
                    resMap = httpClientUtil.sendPostRequest(requestParam, callbackUrl);
                }
                
                long duration = System.currentTimeMillis() - callStartTime;
                httpCode = resMap.get("httpcode");
                content = resMap.get("content");
                Result<String> result = parseCallbackResponse(resMap, content);
                if (ResultCode.SUCCESS.getValue().equals(result.getCode())) {
                    callbackLog.setStatus(InterfaceCallStatusEnum.SUCCESS.getCode());
                    successFlag = true;
                } else {
                    callbackLog.setErrorMessage(result.getMessage());
                }
                callbackLog.setDuration(duration);
            } catch (Exception e) {
                long duration = System.currentTimeMillis() - startTime;
                log.error(TITLE + "Callback exception, reqId={}, duration={}ms, error={}",
                        callbackLog.getReqId(), duration, e.getMessage(), e);
                callbackLog.setDuration(duration);
                callbackLog.setStatus(InterfaceCallStatusEnum.FAILED.getCode());
                callbackLog.setErrorMessage(e.getMessage());
            }
            Integer retryAttempt = retryAttempt1 +1;
            log.warn("retryAttempt old:{}--new:{}", retryAttempt1, retryAttempt);
            if(retryAttempt >= callBackStep.length){
                callbackLog.setStatus(InterfaceCallStatusEnum.FAILED.getCode());
            }
            callbackLog.setUrl(callbackUrl);
            callbackLog.setResponseContent(content);
            callbackLog.setHttpCode(httpCode != null ? Integer.parseInt(httpCode) : null);
            callbackLog.setUpdateTime(new Date());
            callbackLog.setRetryAttempt(retryAttempt);
            interfaceCallLogMapper.updateById(callbackLog);
            if(successFlag){
                successCount.incrementAndGet();
            }else{
                failCount.incrementAndGet();
            }
        }
    }

    /**
     * Simulate timeout by sleeping for specified milliseconds
     */
    private void simulateTimeout(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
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
            log.warn("parseCallbackResponse:{}", content);
            // Try to parse the response JSON
            if (StringUtils.hasText(content) && "success".equalsIgnoreCase(content)) {
                    return new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setMessage("Callback successful");

            } else {
                return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("Business error: " + content);
            }
        } else {
            // HTTP status code is not 200, it is considered as a failure
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("HTTP error: " + httpCode + ", response: " + content);
        }
    }

    /**
     * Simulate mock scenarios for testing callback behavior
     */
    private Result<String> simulateMockScenario(InterfaceCallLogPO callbackLog
            , String mockScenario, long startTime) {
        log.warn(TITLE + "MOCK MODE: Simulating scenario {}", mockScenario);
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
                    simulateTimeout(10000);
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
            log.error(TITLE + "Mock scenario execution failed, reqId={}, scenario={}, error={}"
                    , mockScenario, e.getMessage(), e);
            long duration = System.currentTimeMillis() - startTime;
            String errorMsg = "Mock execution failed: " + e.getMessage();
            updateCallbackLog(callbackLog, null, null, duration, errorMsg);
            interfaceCallLogMapper.updateCallbackStatus(callbackLog.getId(),
                    InterfaceCallStatusEnum.FAILED.getCode(), errorMsg);
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage(errorMsg);
        }
    }

}