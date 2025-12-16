package com.marketingkit.linkgo.hop.controller;

import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.linkgo.domain.location.service.GeoLocationDBService;
import com.marketingkit.linkgo.domain.location.service.GeoLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.dyna.cloud.web.MethodType;
import tech.dyna.cloud.web.PrometheusTimeMethod;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @ClassName GeoLocationController
 * @Date 2025/10/27
 */
@RestController
public class GeoLocationController {

    @Resource
    private GeoLocationService geoLocationService;

    @Resource
    private GeoLocationDBService geoLocationDBService;

    @PostMapping("/geo_location")
    @Operation(summary = "Get GeoLocation By IPS", description = "Get GeoLocation By IPS")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result getGeoLocationByIps(@Parameter(name = "ips", required = true) String ips) {
        try {
            String[] split = ips.split(",");
            List<String> ipList = Arrays.asList(split);
            return new Result().setDate(geoLocationService.getLocationByIps(ipList)).success();
        }catch (Exception e){
            throw new BusinessException(e.getMessage());
        }
    }
}
