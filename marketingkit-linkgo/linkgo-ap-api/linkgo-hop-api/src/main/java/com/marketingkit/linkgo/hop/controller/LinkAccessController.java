package com.marketingkit.linkgo.hop.controller;

import lombok.extern.slf4j.Slf4j;
import tech.dyna.cloud.web.MethodType;
import tech.dyna.cloud.web.PrometheusTimeMethod;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.linkgo.app.linkdomain.LinkGoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
@Tag(name = "Short link access interface")
@Slf4j
public class LinkAccessController {

    @Resource
    LinkGoService linkGoService;

    @GetMapping("/{shortLinkCode}")
    @Operation(summary = "Access short link", description = "Access original link through short link code and redirect")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public void redirectShortLink(@Parameter(name = "Short link code", required = true) @PathVariable String shortLinkCode, HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String targetUrl = linkGoService.accessShortLink(shortLinkCode, request);
            response.sendRedirect(targetUrl);
        } catch (BusinessException be) {
            if (!"500".equals(be.getCode())) {
                response.sendError(Integer.valueOf(be.getCode()), be.getMessage());
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, be.getMessage());
            }
        } catch (Exception e) {
            log.error(String.format("error param: %s, error message: %s", shortLinkCode, e.getMessage()), e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Server processing exception");
        }
    }
}