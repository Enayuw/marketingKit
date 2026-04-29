package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkVisitResultDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.ShortLinkDetailDataDTO;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkVisitLogPO;
import com.marketingkit.linkgo.infrastructure.db.vo.ShortLinkVisitLogStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Short link visit log table Mapper interface
 * </p>
 *
 * @author DEFAULT
 * @since 2025-04-10
 */
@Mapper
public interface ShortLinkVisitLogMapper extends BaseMapper<ShortLinkVisitLogPO> {

    Page<ShortLinkVisitResultDTO> getVisitDetail(Page<ShortLinkVisitResultDTO> page,
                                                 String shortUrl, String linkRuleCode, String queryStartTime, String queryEndTime);

    /**
     * Query access log statistics for a specific date (grouped by link_rule_code, distinguishing valid and invalid visits)
     */
    List<ShortLinkVisitLogStatVO> queryDailyStatByDate(LocalDate statDate);

    /**
     * Pagination query details
     */
    Page<ShortLinkDetailDataDTO> selectDetailDataByPage(Page<ShortLinkDetailDataDTO> page,
                                                         List<String> apiCodeList,
                                                         String linkRuleCode, String startDate,
                                                         String endDate, Integer visitStatus,
                                                         List<String> smsTemplate);

    /**
     * Query statistics summary from visit log (optimized)
     */
    Map<String, Object> selectStatisticsSummaryFromVisitLog(List<String> apiCodeList, String linkRuleCode,
                                                             String startDate, String endDate,
                                                             Integer visitStatus, List<String> smsTemplateList);

    /**
     * Query details data summary
     */
    Map<String, Object> selectStatisticsSummaryByRuleCodesAndSmsTemplate(List<String> linkRuleCodes, List<String> smsTemplateList);

    /**
     * Query visit statistics by rule codes and SMS template (for statistics data)
     */
    List<Map<String, Object>> selectVisitStatisticsByRuleCodesAndSmsTemplate(List<String> linkRuleCodes, List<String> smsTemplateList);

    /**
     * Query visit log record by request ID
     * Used by callback retry job to get visit log data
     *
     * @param reqId request ID
     * @return visit log record
     */
    ShortLinkVisitLogPO selectByReqId(@Param("reqId") String reqId);

    /**
     * Query IPs that access the same short link exceeding specified times
     * 
     * @param visitDate Visit date
     * @param threshold Threshold value
     * @return IP access statistics list (Map keys: ip, maxVisitCount)
     */
    List<Map<String, Object>> findIpExceedingSingleLinkLimit(
        @Param("visitDate") LocalDate visitDate, 
        @Param("threshold") int threshold);


    /**
     * Query unanalyzed visit log records (browser_name is NULL)
     * Used by device info analysis job
     * 
     * @param limit Maximum number of records to query
     * @return List of unanalyzed visit log records
     */
    List<ShortLinkVisitLogPO> selectUnanalyzedRecords(@Param("limit") int limit);

    /**
     * Query min and max ID of unanalyzed records
     * 
     * @return Map with keys: minId, maxId
     */
    Map<String, Object> selectUnanalyzedIdRange();

    /**
     * Query unanalyzed records by ID range
     * 
     * @param minId Minimum ID (inclusive)
     * @param maxId Maximum ID (inclusive)
     * @param limit Maximum number of records
     * @return List of unanalyzed visit log records
     */
    List<ShortLinkVisitLogPO> selectUnanalyzedRecordsByIdRange(
        @Param("minId") Long minId,
        @Param("maxId") Long maxId,
        @Param("limit") int limit);

    /**
     * Batch update device info fields
     * 
     * @param record Visit log record with updated device info
     * @return Number of records updated
     */
    int updateDeviceInfo(ShortLinkVisitLogPO record);

    /**
     * Query IPs that access different target_keys (phone numbers) exceeding specified count
     * Used for IP blacklist monitoring
     *
     * @param visitDate Visit date
     * @param threshold Threshold value
     * @return IP access statistics list (Map keys: ip, targetKeyCount)
     */
    List<Map<String, Object>> findIpExceedingDifferentTargetKeyLimit(
        @Param("visitDate") LocalDate visitDate,
        @Param("threshold") int threshold);

    /**
     * Query IPs that access the same short link exceeding specified times for specific apiCodes
     *
     * @param visitDate Visit date
     * @param apiCodeList List of apiCodes to filter
     * @param threshold Threshold value
     * @return IP access statistics list (Map keys: ip, apiCode, maxVisitCount)
     */
    List<Map<String, Object>> findIpExceedingSingleLinkLimitByApiCodes(
        @Param("visitDate") LocalDate visitDate,
        @Param("apiCodeList") List<String> apiCodeList,
        @Param("threshold") int threshold);

    /**
     * Query IPs that access different target_keys exceeding specified count for specific apiCodes
     *
     * @param visitDate Visit date
     * @param apiCodeList List of apiCodes to filter
     * @param threshold Threshold value
     * @return IP access statistics list (Map keys: ip, apiCode, targetKeyCount)
     */
    List<Map<String, Object>> findIpExceedingDifferentTargetKeyLimitByApiCodes(
        @Param("visitDate") LocalDate visitDate,
        @Param("apiCodeList") List<String> apiCodeList,
        @Param("threshold") int threshold);
}
