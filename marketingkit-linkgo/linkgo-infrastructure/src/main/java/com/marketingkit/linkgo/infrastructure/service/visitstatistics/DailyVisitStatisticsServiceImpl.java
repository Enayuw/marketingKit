package com.marketingkit.linkgo.infrastructure.service.visitstatistics;

import com.marketingkit.common.utils.AlertLog;
import com.marketingkit.common.enums.AlarmSendCodeEnum;
import com.marketingkit.linkgo.domain.visitstatistics.DailyVisitStatisticsService;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkDailyStatMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.ShortLinkVisitLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ShortLinkDailyStatPO;
import com.marketingkit.linkgo.infrastructure.db.vo.ShortLinkVisitLogStatVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Short link daily visit statistics service implementation
 * @author allen.lee
 * @date 2025/4/10
 */
@Slf4j
@Service
public class DailyVisitStatisticsServiceImpl implements DailyVisitStatisticsService {

    @Resource
    private ShortLinkVisitLogMapper visitLogMapper;

    @Resource
    private ShortLinkDailyStatMapper shortLinkDailyStatMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void action(String actionDate) {
        try {
            log.info("Starting short link access statistics, statistics start date: {}", actionDate);
            LocalDate statDate = LocalDate.parse(actionDate, DATE_FORMATTER);
            
            // 1. Query access log statistics data from the specified date (grouped by link_rule_code, distinguishing valid and invalid access)
            List<ShortLinkVisitLogStatVO> statVOList = visitLogMapper.queryDailyStatByDate(statDate);
            if (statVOList == null || statVOList.isEmpty()) {
                log.info("No access records from the specified date, statistics start date: {}", actionDate);
                return;
            }
            
            log.info("Retrieved {} short link statistics data, starting to write to statistics table", statVOList.size());
            
            // 2. Iterate through the statistics results, write or update the daily statistics table
            for (ShortLinkVisitLogStatVO statVO : statVOList) {
                try {
                    // Build daily statistics record
                    ShortLinkDailyStatPO dailyStat = ShortLinkDailyStatPO.builder()
                            .apiCode(statVO.getApiCode())
                            .linkRuleCode(statVO.getLinkRuleCode())
                            .statDate(statVO.getVisitDate())
                            .pv(statVO.getPv())
                            .uv(statVO.getUv())
                            .invalidPv(statVO.getInvalidPv())
                            .build();
                    
                    // Check if there is already a statistics record for this rule on the current day
                    ShortLinkDailyStatPO existingStat = shortLinkDailyStatMapper.findByLinkRuleCodeAndDate(
                            statVO.getLinkRuleCode(), statVO.getVisitDate());
                    
                    if (existingStat != null) {
                        // Update if it exists
                        shortLinkDailyStatMapper.updateStat(
                                existingStat.getId(), 
                                statVO.getPv(), statVO.getUv(),
                                statVO.getInvalidPv());
                    } else {
                        // Insert if it doesn't exist
                        shortLinkDailyStatMapper.insert(dailyStat);
                    }
                } catch (Exception e) {
                    log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                            "Error occurred while processing rule [" + statVO.getLinkRuleCode() + "] statistics data! Error message: " + e.getMessage()), e);
                }
            }
            
            log.info("Short link access statistics task completed, statistics start date: {}", actionDate);
        } catch (Exception e) {
            log.warn(AlertLog.buildWarnMessage(AlarmSendCodeEnum.SHORTLINK_SERVICEERROR.getCode(),
                    "Error occurred in short link statistics service! Statistics start date: " + actionDate + "! Error message: " + e.getMessage()), e);
        }
    }
}
