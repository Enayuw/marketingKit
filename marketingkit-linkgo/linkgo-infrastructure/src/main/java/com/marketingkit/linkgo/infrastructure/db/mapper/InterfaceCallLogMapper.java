package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.InterfaceCallLogPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Interface call log mapper
 * 
 * @author allen.lee
 * @date 2025/9/18
 */
@Mapper
public interface InterfaceCallLogMapper extends BaseMapper<InterfaceCallLogPO> {

    /**
     * Update interface call log by reqId and retry attempt
     *
     * @param log interface call log
     * @return affected rows
     */
    int updateByReqIdAndRetryAttempt(InterfaceCallLogPO log);

    /**
     * Query failed callback records for retry
     * Query records with status=FAILED and retry_attempt < maxRetryAttempt
     *
     * @param maxRetryAttempt max retry attempts (usually 3)
     * @return list of callback records that need retry
     */
    List<InterfaceCallLogPO> selectFailedCallbacksForRetry(@Param("maxRetryAttempt") int maxRetryAttempt);

    /**
     * Query failed callback records for retry
     * Query records with status=FAILED and retry_attempt < maxRetryAttempt
     *
     * @param status interface_call_log status
     * @param startTime Job execution time start
     * @param endTime Job execution time end
     * @param apiCode apiCode
     * @param ruleGroupCode ruleGroupCode
     * @param lessThanRetryAttempt less than retryAttempt
     * @param beginId id
     * @param pageSize pageSize
     * @return list of callback records that need retry
     */
    List<InterfaceCallLogPO> selectCallbacksByStatus(@Param("status") String status
            , @Param("startTime") String startTime
            , @Param("endTime") String endTime
            , @Param("apiCode") String apiCode
            , @Param("ruleGroupCode") String ruleGroupCode
            , @Param("lessThanRetryAttempt") int lessThanRetryAttempt
            , @Param("beginId") long beginId
            , @Param("pageSize") int pageSize);

    /**
     * Update callback status
     *
     * @param id record ID
     * @param status new status
     * @param errorMessage error message
     * @return affected rows
     */
    int updateCallbackStatus(@Param("id") Long id, 
                            @Param("status") String status, 
                            @Param("errorMessage") String errorMessage);

}
