package com.marketingkit.linkgo.infrastructure.service.callback;

import com.marketingkit.common.model.result.Result;
import com.marketingkit.common.model.result.ResultCode;
import com.marketingkit.common.utils.DateTimeUtil;
import com.marketingkit.linkgo.domain.callback.service.CallbackRetryDomainService;
import com.marketingkit.linkgo.domain.common.enums.InterfaceCallStatusEnum;
import com.marketingkit.linkgo.domain.linkrule.vo.CustomerInterfaceConfigVO;
import com.marketingkit.linkgo.infrastructure.db.mapper.InterfaceCallLogMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkVisitLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.InterfaceCallLogPO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkVisitLogPO;
import com.marketingkit.linkgo.domain.callback.service.CustomerInterfaceConfigService;
import com.marketingkit.linkgo.infrastructure.service.client.Internal.siyu.SiyuCallbackClient;
import com.marketingkit.linkgo.infrastructure.service.client.Internal.step.StepCallbackClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static com.marketingkit.common.utils.StepUtils.callBackStep;

/**
 * Callback retry domain service implementation
 * 
 * @author allen.lee
 * @date 2025/9/25
 */
@Slf4j
@Service
public class CallbackRetryDomainServiceImpl implements CallbackRetryDomainService {

    private final static String TITLE = "[CallbackRetryDomainService]";
    private final static int MAX_RETRY_ATTEMPT = 3;

    @Resource
    private InterfaceCallLogMapper interfaceCallLogMapper;
    
    @Resource
    private ShortLinkVisitLogMapper shortLinkVisitLogMapper;
    
    @Resource
    private CustomerInterfaceConfigService customerInterfaceConfigService;
    
    @Resource
    private SiyuCallbackClient siyuCallbackClient;
    @Resource
    private StepCallbackClient stepCallbackClient;

    @Override
    public Result<String> executeCallbackRetry() {
        try {

            List<InterfaceCallLogPO> failedCallbacks = interfaceCallLogMapper.selectFailedCallbacksForRetry(MAX_RETRY_ATTEMPT);
            
            if (CollectionUtils.isEmpty(failedCallbacks)) {
                return new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setMessage("No failed callbacks to retry");
            }
            
            log.info(TITLE + " Found {} failed callback records to retry", failedCallbacks.size());
            
            int successCount = 0;
            int failedCount = 0;
            
            for (InterfaceCallLogPO failedCallback : failedCallbacks) {
                try {
                    interfaceCallLogMapper.updateCallbackStatus(
                            failedCallback.getId(), 
                            InterfaceCallStatusEnum.RETRY.getCode(), 
                            "Domain service retrying");
                    
                    ShortLinkVisitLogPO visitLog = shortLinkVisitLogMapper.selectByReqId(failedCallback.getReqId());
                    if (visitLog == null) {
                        log.warn(TITLE + " Cannot find corresponding visit log, reqId={}", failedCallback.getReqId());
                        interfaceCallLogMapper.updateCallbackStatus(
                                failedCallback.getId(),
                                InterfaceCallStatusEnum.FAILED.getCode(),
                                "Cannot find corresponding visit log");
                        failedCount++;
                        continue;
                    }
                    
                    Result<String> callbackUrlResult = customerInterfaceConfigService.getCallbackUrl(visitLog.getApiCode());
                    if (!ResultCode.SUCCESS.getValue().equals(callbackUrlResult.getCode())) {
                        log.warn(TITLE + " Failed to get callback URL from interface config, reqId={}, apiCode={}, error={}", 
                                failedCallback.getReqId(), visitLog.getApiCode(), callbackUrlResult.getMessage());
                        interfaceCallLogMapper.updateCallbackStatus(
                                failedCallback.getId(),
                                InterfaceCallStatusEnum.FAILED.getCode(),
                                "Failed to get callback URL: " + callbackUrlResult.getMessage());
                        failedCount++;
                        continue;
                    }
                    
                    String callbackUrl = callbackUrlResult.getData();
                    // Get mock info from result message
                    String mockInfo = callbackUrlResult.getMessage();
                    int nextRetryAttempt = failedCallback.getRetryAttempt() + 1;
                    
                    Result<String> callbackResult = siyuCallbackClient.executeCallbackWithRetry(visitLog, callbackUrl, mockInfo, nextRetryAttempt);
                    
                    if (ResultCode.SUCCESS.getValue().equals(callbackResult.getCode())) {
                        successCount++;
                    } else {
                        failedCount++;
                        log.warn(TITLE + " Callback retry failed, reqId={}, retryAttempt={}, error={}", 
                                failedCallback.getReqId(), nextRetryAttempt, callbackResult.getMessage());
                        
                        if (nextRetryAttempt >= MAX_RETRY_ATTEMPT) {
                            log.warn(TITLE + " Max retry attempts reached, stop retrying, reqId={}", failedCallback.getReqId());
                        }
                    }
                    
                } catch (Exception e) {
                    failedCount++;
                    log.error(TITLE + " Exception occurred when processing retry callback, reqId={}, error={}", 
                            failedCallback.getReqId(), e.getMessage(), e);
                    
                    try {
                        interfaceCallLogMapper.updateCallbackStatus(
                                failedCallback.getId(),
                                InterfaceCallStatusEnum.FAILED.getCode(),
                                "Retry processing exception: " + e.getMessage());
                    } catch (Exception updateException) {
                        log.error(TITLE + " Failed to update callback status, reqId={}, error={}", 
                                failedCallback.getReqId(), updateException.getMessage());
                    }
                }
            }
            
            String resultMessage = String.format("Callback retry completed, processed %d records, success %d, failed %d", 
                    failedCallbacks.size(), successCount, failedCount);

            return new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setMessage(resultMessage);
                    
        } catch (Exception e) {
            log.error(TITLE + " Callback retry process failed, error={}", e.getMessage(), e);
            return new Result<String>().setCode(ResultCode.FAIL.getValue()).setMessage("Callback retry process failed: " + e.getMessage());
        }
    }


    @Override
    public Result<String> executeStepCallbackRetry(int shardingTotalCount, List<Integer> shardingItems) {
        AtomicLong successCount = new AtomicLong();
        AtomicLong failCount = new AtomicLong();
        ExecutorService executor = Executors.newFixedThreadPool(10);
        try {
            List<CustomerInterfaceConfigVO> configList = customerInterfaceConfigService.getListAll();
            if(null != configList){
                List<CompletableFuture<Void>> futures = new ArrayList<>();
                for (CustomerInterfaceConfigVO config : configList) {
                    Long id = config.getId();
                    long currShardItems = id % shardingTotalCount;
                    if (!CollectionUtils.isEmpty(shardingItems) && shardingItems.stream().anyMatch(i -> {
                        return i == currShardItems;
                    })){
                        String apiCode = config.getApiCode();
                        String ruleGroupCode = config.getRuleGroupCode();
                        long beginId = 0;
                        int pageSize = 2000;
                        LocalDateTime now = LocalDateTime.now();
                        LocalDateTime startTime = LocalDateTime.now().minusDays(3);
                        String startTimeString = DateTimeUtil.getNowTimeString(startTime);
                        String endTimeString = DateTimeUtil.getNowTimeString(now);
                        boolean runFlag = true;
                        while(runFlag){
                            // Paging query callback data
                            List<InterfaceCallLogPO> pendingCallbackList = interfaceCallLogMapper
                                    .selectCallbacksByStatus(InterfaceCallStatusEnum.PENDING.getCode()
                                            , startTimeString, endTimeString, apiCode, ruleGroupCode
                                            , callBackStep.length, beginId, pageSize);
                            if (CollectionUtils.isEmpty(pendingCallbackList)) {
                                runFlag = false;
                            } else {
                                CompletableFuture<Void> resultCompletableFuture = CompletableFuture.runAsync(() -> {
                                    try {
                                        stepCallbackClient.executeCallback(config, pendingCallbackList, successCount, failCount, now);
                                    }catch (Exception e){
                                        log.error("step executeCallback apiCode:{}-ruleGroupCode:{}-exception:"
                                                , apiCode, ruleGroupCode, e);
                                    }
                                }, executor);
                                futures.add(resultCompletableFuture);
                                if (pendingCallbackList.size() < pageSize) {
                                    runFlag = false;
                                } else {
                                    beginId = pendingCallbackList.get(pendingCallbackList.size() - 1).getId();
                                }
                            }
                        }
                    }
                }
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).get(5, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            log.error(TITLE + "step Callback retry process failed, successCount:{}--failCount:{}--"
                    , successCount, failCount, e);
            return new Result<String>().setCode(ResultCode.FAIL.getValue())
                    .setMessage("Callback retry process failed: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
        String message = "total-successCount:" + successCount.get() + "--failCount:" + failCount.get();
        return new Result<String>().setCode(ResultCode.SUCCESS.getValue()).setDate(message);
    }

}
