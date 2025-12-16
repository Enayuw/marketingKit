package com.marketingkit.linkgo.admin.controller;

import tech.dyna.cloud.web.MethodType;
import tech.dyna.cloud.web.PrometheusTimeMethod;
import com.alibaba.fastjson2.JSON;
import com.marketingkit.linkgo.admin.vo.common.ApiResult;
import com.marketingkit.linkgo.admin.vo.linkgo.LinkRequest;
import com.marketingkit.linkgo.admin.vo.linkgo.LinkRequestBatchVO;
import com.marketingkit.linkgo.app.linkdomain.LinkGoService;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/admin/linkgo")
@Tag(name = "Short link management interface")
@RequiredArgsConstructor
public class LinkGoController {

    @Resource
    LinkGoService linkGoService;

    @PostMapping("/generate")
    @Operation(summary = "Create short link", description = "Generate short link from long link, supports custom short link code (internal network access only)")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public ApiResult<String> createShortLink(
            @Parameter(name = "Short link generation request", required = true)
            @RequestBody @Validated LinkRequest request) {
            String shortLink = linkGoService.createShortLink(request.getLinkRuleCode(), request.getApiCode(), request.getLinkParams());
            return new ApiResult<String>().setData(shortLink).success();

    }

    @PostMapping("/batchGenerate")
    @Operation(summary = "Batch create short links", description = "Generate short links in batch based on long links")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public ApiResult<BatchLinkResDTO> batchCreateShortLink(
            @Parameter(name = "Short link batch generation request", required = true)
            @RequestBody @Validated LinkRequestBatchVO request) {
        BatchLinkResDTO shortLink = linkGoService.createBatchShortLink(request.getLinkRuleCode(), request.getApiCode(), JSON.toJSONString(request.getBatchLinkParams()));
        return new ApiResult<BatchLinkResDTO>().setData(shortLink).success();

    }



}