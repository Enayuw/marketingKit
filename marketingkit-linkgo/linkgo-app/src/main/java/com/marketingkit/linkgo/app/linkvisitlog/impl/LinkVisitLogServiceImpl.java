package com.marketingkit.linkgo.app.linkvisitlog.impl;

import com.marketingkit.linkgo.app.linkvisitlog.LinkVisitLogService;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.StatisticsSummaryDTO;
import com.marketingkit.linkgo.domain.linkvisitlog.service.LinkVisitLogDoMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class LinkVisitLogServiceImpl implements LinkVisitLogService {

    @Resource
    private LinkVisitLogDoMainService linkVisitLogDoMainService;

    @Override
    public StatisticsSummaryDTO getStatisticsSummary(String apiCode, String linkRuleCode, String startDate,
                                                    String endDate, Integer visitStatus, List<String> smsTemplate) {
        return linkVisitLogDoMainService.getStatisticsSummary(apiCode, linkRuleCode, startDate, endDate, visitStatus, smsTemplate);
    }

    @Override
    public PageResultReturnDTO getDetailData(String apiCode, String linkRuleCode, String startDate,
                                             String endDate, Integer visitStatus, List<String> smsTemplate, int current, int size) {
        return linkVisitLogDoMainService.getDetailDataOnly(apiCode, linkRuleCode, startDate, endDate, visitStatus, smsTemplate, current, size);
    }


}
