package com.marketingkit.linkgo.admin.controller;

import com.alibaba.fastjson.JSON;
import com.marketingkit.linkgo.admin.vo.*;
import com.marketingkit.linkgo.admin.vo.common.ApiResult;
import com.marketingkit.linkgo.admin.vo.common.PageResultReturn;
import com.marketingkit.linkgo.app.auth.AuthAppService;
import com.marketingkit.linkgo.app.linkdetails.LinkDetailsService;
import com.marketingkit.linkgo.app.linkrule.LinkRuleService;
import com.marketingkit.linkgo.app.linkvisitlog.LinkVisitLogService;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import com.marketingkit.linkgo.domain.dto.PageResultReturnDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.StatisticsSummaryDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.StatisticsOverallSummaryDTO;
import com.marketingkit.linkgo.infrastructure.context.ThreadContextInfo;
import com.marketingkit.linkgo.infrastructure.service.ExportI18nService;
import com.marketingkit.linkgo.infrastructure.config.InternationalConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/link/rule")
@Tag(name = "Short link rule related interfaces")
@RequiredArgsConstructor
@Slf4j
public class LinkRuleController {

    @Resource
    LinkDetailsService linkDetailsService;

    @Resource
    LinkRuleService linkRuleService;

    @Resource
    LinkVisitLogService linkVisitLogService;

    @Resource
    AuthAppService authAppService;

    @Resource
    ExportI18nService exportI18nService;

    @Resource
    InternationalConfig internationalConfig;

    @Operation(summary = "Domain list", description = "Domain list")
    @GetMapping("/domainlist")
    @Parameters({@Parameter(name = "apiCode", in = ParameterIn.QUERY)})
    public ApiResult domainlist(@RequestParam(required = false) String apiCode) {
        return new ApiResult<>().success(linkRuleService.selectDomainByPage(apiCode));
    }

    @Operation(summary = "Search Rule Names", description = "Fuzzy search short link rule names by keyword")
    @GetMapping("/ruleNames")
    @Parameters({@Parameter(name = "keyword", description = "Search keyword", in = ParameterIn.QUERY, schema = @Schema(type = "string"))})
    public ApiResult ruleNames(@RequestParam(required = false) String keyword) {
        try {
            String apiCode = authAppService.getUserApiCode();
            return new ApiResult<>().success(linkRuleService.searchRuleNames(apiCode, keyword));
        } catch (Exception ex) {
            log.error("Failed to search rule names", ex);
            return new ApiResult<>().fail("Failed to search rule names!");
        }
    }


    @Operation(summary = "Add/Update transfer rule", description = "")
    @PostMapping("/saveOrUpdate")
    public ApiResult<Boolean> saveOrUpdate(@RequestBody @Validated ShortLinkTransferRuleVO vo) {
        //Get user context
        return new ApiResult<Boolean>().success(linkRuleService.saveOrUpdate(JSON.toJSONString(vo)));
    }

    @Operation(summary = "Delete transfer rule", description = "")
    @PostMapping("/delRule")
    public ApiResult delRule(@RequestParam Long id) {
        return new ApiResult().fromResult(linkRuleService.delRule(id), 1);
    }

    @Operation(summary = "Transfer rule list", description = "Transfer rule list")
    @GetMapping("/rulelist")
    @Parameters({@Parameter(name = "current", description = "Page number", in = ParameterIn.QUERY,schema = @Schema(type = "integer",defaultValue = "1"))
            , @Parameter(name = "size", description = "Page size", in = ParameterIn.QUERY,schema = @Schema(type = "integer",defaultValue = "10"))
            , @Parameter(name = "linkRuleName", description = "Transfer rule name", in = ParameterIn.QUERY, schema = @Schema(type = "string"))
            , @Parameter(name = "queryStartTime", description = "Query start time", in = ParameterIn.QUERY, schema = @Schema(type = "string"))
            , @Parameter(name = "queryEndTime", description = "Query end time", in = ParameterIn.QUERY, schema = @Schema(type = "string"))})
    public ApiResult<PageResultReturn> rulelist(@RequestParam(defaultValue = "1") int current
            , @RequestParam(defaultValue = "10") int size
            , @RequestParam(required = false) String linkRuleName
            , @RequestParam(required = false) String queryStartTime
            , @RequestParam(required = false) String queryEndTime) {

        String apiCode = authAppService.getUserApiCode();
        PageResultReturn pageResultReturn = new PageResultReturn<>();
        PageResultReturnDTO pageResultReturnDTO = linkRuleService.selectTransferRuleByPage(apiCode, linkRuleName, queryStartTime, queryEndTime, current, size);
        BeanUtils.copyProperties(pageResultReturnDTO, pageResultReturn);
        return new ApiResult<PageResultReturn>().success(pageResultReturn);
    }

    @Operation(summary = "Transfer rule details", description = "Transfer rule details")
    @GetMapping("/ruleDetail")
    @Parameters({@Parameter(name = "current", description = "Page number", in = ParameterIn.QUERY, schema = @Schema(type = "integer",defaultValue = "1"))
            , @Parameter(name = "size", description = "Page size", in = ParameterIn.QUERY, schema = @Schema(type = "integer",defaultValue = "10"))
            , @Parameter(name = "linkRuleCode", description = "Transfer code", in = ParameterIn.QUERY, schema = @Schema(type = "string"))
            , @Parameter(name = "shortUrl", description = "Short link URL", in = ParameterIn.QUERY, schema = @Schema(type = "string"))
            , @Parameter(name = "queryStartTime", description = "Query start time", in = ParameterIn.QUERY, schema = @Schema(type = "string"))
            , @Parameter(name = "queryEndTime", description = "Query end time", in = ParameterIn.QUERY, schema = @Schema(type = "string"))})
    public ApiResult<PageResultReturn> ruleDetail(@RequestParam(defaultValue = "1") int current
            , @RequestParam(defaultValue = "10") int size
            , @RequestParam(required = false) String shortUrl
            , @RequestParam(required = false) String linkRuleCode
            , @RequestParam(required = false) String queryStartTime
            , @RequestParam(required = false) String queryEndTime) {

        PageResultReturn pageResultReturn = new PageResultReturn<>();
        PageResultReturnDTO resultReturnDTO = linkRuleService.selectRuleDetailByPage(shortUrl, linkRuleCode, queryStartTime, queryEndTime, current, size);
        BeanUtils.copyProperties(resultReturnDTO, pageResultReturn);
        return new ApiResult<PageResultReturn>().success(pageResultReturn);
    }

    @Operation(summary = "Statistics Summary", description = "Get Short Link Statistics Summary")
    @PostMapping("/statistics/summary")
    public ApiResult<StatisticsOverallSummaryVO> getStatisticsSummary(@RequestBody @Validated ShortLinkStatisticsVO vo) {
        try {
            // Check if statistics function is restricted based on international configuration
            if (internationalConfig.isOpenType()) {
                log.warn("Statistics Summary function is restricted when international type is 'open'");
                return new ApiResult<StatisticsOverallSummaryVO>().fail("This feature is currently restricted for use");
            }

            String apiCode = authAppService.getUserApiCode();
            StatisticsOverallSummaryDTO summaryDTO = linkRuleService.getStatisticsOverallSummary(
                    apiCode, vo.getLinkRuleCodes(), vo.getApiCodes(),
                    vo.getCreateStartDate(), vo.getCreateEndDate(), vo.getIsValid(), vo.getSmsTemplate());

            // Convert DTO to VO
            StatisticsOverallSummaryVO result = new StatisticsOverallSummaryVO();
            BeanUtils.copyProperties(summaryDTO, result);

            return new ApiResult<StatisticsOverallSummaryVO>().success(result);
        } catch (Exception ex) {
            log.error("Failed to get statistics summary", ex);
            return new ApiResult<StatisticsOverallSummaryVO>().fail("Failed to get statistics summary!");
        }
    }

    @Operation(summary = "Statistics Data", description = "Get Short Link Statistics Data")
    @PostMapping("/statistics/data")
    public ApiResult<StatisticsPageResultVO> getStatisticsData(@RequestBody @Validated ShortLinkStatisticsVO vo) {
        try {
            // Check if statistics function is restricted based on international configuration
            if (internationalConfig.isOpenType()) {
                log.warn("Statistics Data function is restricted when international type is 'open'");
                return new ApiResult<StatisticsPageResultVO>().fail("This feature is currently restricted for use");
            }

            String apiCode = authAppService.getUserApiCode();
            PageResultReturnDTO pageResultReturnDTO = linkRuleService.getStatisticsDataOnly(
                    apiCode, vo.getLinkRuleCodes(), vo.getApiCodes(),
                    vo.getCreateStartDate(), vo.getCreateEndDate(), vo.getIsValid(), vo.getSmsTemplate(),
                    vo.getCurrent(), vo.getSize());

            // Convert to VO (only detail data, no summary)
            StatisticsPageResultVO result = new StatisticsPageResultVO();
            BeanUtils.copyProperties(pageResultReturnDTO, result);

            return new ApiResult<StatisticsPageResultVO>().success(result);
        } catch (Exception ex) {
            log.error("Failed to get statistics data", ex);
            return new ApiResult<StatisticsPageResultVO>().fail("Failed to get statistics data!");
        }
    }

    @Operation(summary = "Export Statistics Data", description = "Export Short Link Statistics Data as CSV File")
    @PostMapping("/statistics/export")
    public void exportStatistics(@RequestBody @Validated ShortLinkStatisticsVO vo,
                                @RequestParam(defaultValue = "zh") String language,
                                HttpServletResponse response) {
        try {
            // Check if export function is restricted based on international configuration
            if (internationalConfig.isOpenType()) {
                log.warn("Export Statistics Data function is restricted when international type is 'open'");
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"This feature is currently restricted for use\"}");
                return;
            }
            String apiCode = authAppService.getUserApiCode();

            // Export data with language parameter and SMS template filter
            byte[] csvData = linkRuleService.exportStatisticsData(apiCode, vo.getLinkRuleCodes(), vo.getApiCodes(),
                    vo.getCreateStartDate(), vo.getCreateEndDate(), vo.getIsValid(), vo.getSmsTemplate(), language);

            // Generate filename based on language
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = exportI18nService.getFilename(language);

            // Fallback to default if filename is null or empty
            if (filename == null || filename.isBlank()) {
                filename = "short_link_statistics";
            }

            String fileName = filename + "_" + timestamp + ".csv";

            // URL encode filename for proper HTTP header handling
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString())
                    .replaceAll("\\+", "%20");

            // Set response headers
            response.setContentType("text/csv;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);
            response.setHeader("Cache-Control", "no-cache");

            // Write response
            response.getOutputStream().write(csvData);
            response.getOutputStream().flush();

        } catch (Exception ex) {
            log.error("Failed to export statistics data", ex);
            try {
                response.setStatus(500);
                response.getWriter().write("Export failed: " + ex.getMessage());
            } catch (IOException e) {
                log.error("Failed to write error response", e);
            }
        }
    }

    @Operation(summary = "Statistics Summary", description = "Get Short Link Statistics Summary")
    @PostMapping("/detail/statistics")
    public ApiResult<StatisticsSummaryVO> getStatistics(@RequestBody @Validated ShortLinkDetailVO vo) {
        try {
            // Check if statistics function is restricted based on international configuration
            if (internationalConfig.isOpenType()) {
                log.warn("Statistics function is restricted when international type is 'open'");
                return new ApiResult<StatisticsSummaryVO>().fail("This feature is currently restricted for use");
            }

            String apiCode = authAppService.getUserApiCode();
            StatisticsSummaryDTO summaryDTO = linkVisitLogService.getStatisticsSummary(
                    apiCode, vo.getLinkRuleCode(), vo.getStartDate(),
                    vo.getEndDate(), vo.getVisitStatus(), vo.getSmsTemplate());

            // Convert DTO to VO
            StatisticsSummaryVO result = new StatisticsSummaryVO();
            BeanUtils.copyProperties(summaryDTO, result);

            return new ApiResult<StatisticsSummaryVO>().success(result);
        } catch (Exception ex) {
            log.error("Failed to get statistics summary", ex);
            return new ApiResult<StatisticsSummaryVO>().fail("Failed to get statistics summary!");
        }
    }

    @Operation(summary = "Detail Data", description = "Get Short Link Detail Data")
    @PostMapping("/detail/data")
    public ApiResult<DetailPageResultVO> getDetail(@RequestBody @Validated ShortLinkDetailVO vo) {
        try {
            // Check if detail function is restricted based on international configuration
            if (internationalConfig.isOpenType()) {
                log.warn("Detail data function is restricted when international type is 'open'");
                return new ApiResult<DetailPageResultVO>().fail("This feature is currently restricted for use");
            }

            String apiCode = authAppService.getUserApiCode();
            PageResultReturnDTO pageResultReturnDTO = linkVisitLogService.getDetailData(
                    apiCode, vo.getLinkRuleCode(), vo.getStartDate(),
                    vo.getEndDate(), vo.getVisitStatus(), vo.getSmsTemplate(), vo.getCurrent(), vo.getSize());

            // Convert to VO (only detail data, no summary)
            DetailPageResultVO result = new DetailPageResultVO();
            BeanUtils.copyProperties(pageResultReturnDTO, result);

            return new ApiResult<DetailPageResultVO>().success(result);
        } catch (Exception ex) {
            log.error("Failed to get detail data", ex);
            return new ApiResult<DetailPageResultVO>().fail("Failed to get detail data!");
        }
    }

    @PostMapping("/createTask")
    @Parameters({
            @Parameter(name = "taskName", description = "Task name", in = ParameterIn.QUERY, schema = @Schema(type = "string")),
            @Parameter(name = "dataSource", description = "Data source name", in = ParameterIn.QUERY, schema = @Schema(type = "integer")),
            @Parameter(name = "exportHeaders", description = "Export headers", in = ParameterIn.QUERY, schema = @Schema(type = "string")),
            @Parameter(name = "fieldMapping", description = "Field mapping relationship JSON", in = ParameterIn.QUERY, schema = @Schema(type = "string")),
            @Parameter(name = "queryCondition", description = "Query condition configuration JSON", in = ParameterIn.QUERY, schema = @Schema(type = "string")),
            @Parameter(name = "estimatedRows", description = "Estimated data volume", in = ParameterIn.QUERY, schema = @Schema(type = "integer")),
            @Parameter(name = "fileNameTemplate", description = "Export file name", in = ParameterIn.QUERY, schema = @Schema(type = "string"))
    })
    public ApiResult<Boolean> createTask(
            @RequestParam(required = false) String taskName,
            @RequestParam Integer dataSource,
            @RequestParam String exportHeaders,
            @RequestParam String fieldMapping,
            @RequestParam(required = false) String queryCondition,
            @RequestParam Long estimatedRows,
            @RequestParam(required = false) String fileNameTemplate
    ) {
        try {
            // Check if createTask function is restricted based on international configuration
            if (internationalConfig.isOpenType()) {
                log.warn("CreateTask function is restricted when international type is 'open'");
                return new ApiResult<Boolean>().fail("This feature is currently restricted for use");
            }

            MarketingUserDetail user = ThreadContextInfo.getUser();
            String userName = user.getUserName();

            return new ApiResult<Boolean>().success(linkRuleService.createTask(taskName, dataSource,
                    exportHeaders, fieldMapping, queryCondition
                    , estimatedRows, fileNameTemplate, userName));
        } catch (Exception ex) {
            return new ApiResult<Boolean>().fail("Error creating export task!");
        }
    }

    @Operation(summary = "Get SMS Templates", description = "Get all available SMS template names for filtering")
    @GetMapping("/sms-templates")
    public ApiResult<List<String>> getSmsTemplates() {
        try {
            String apiCode = authAppService.getUserApiCode();
            List<String> smsTemplates = linkDetailsService.getSmsTemplates(apiCode);
            return new ApiResult<List<String>>().success(smsTemplates);
        } catch (Exception ex) {
            log.error("Failed to get SMS templates", ex);
            return new ApiResult<List<String>>().fail("Failed to get SMS templates!");
        }
    }

}
