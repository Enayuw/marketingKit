package com.marketingkit.linkgo.admin.controller;

import com.google.common.annotations.VisibleForTesting;
import com.marketingkit.common.exception.BusinessException;
import com.marketingkit.common.model.result.Result;
import com.marketingkit.linkgo.infrastructure.util.CountryReferenceExcelParser;
import com.marketingkit.linkgo.domain.location.dto.CountryCompareResultItem;
import com.marketingkit.linkgo.domain.location.dto.CountryReferenceDTO;
import com.marketingkit.linkgo.domain.location.dto.GeoLocationClearRequest;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import com.marketingkit.linkgo.domain.location.service.GeoLocationCompareService;
import com.marketingkit.linkgo.domain.location.service.GeoLocationService;
import com.marketingkit.linkgo.domain.location.service.GeoLocationTranslateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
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
    private GeoLocationTranslateService geoLocationTranslateService;

    @Resource
    private GeoLocationCompareService geoLocationCompareService;

    @VisibleForTesting
    @PostMapping("/geo_location")
    @Operation(summary = "Get GeoLocation By IPS", description = "Get GeoLocation By IPS")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result getGeoLocationByIps(@Parameter(name = "ip", required = true) String ip) {
        try {
            return new Result().setDate(geoLocationService.getLocationByIpsTest(ip)).success();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @VisibleForTesting
    @PostMapping("/geo_location_priority")
    @Operation(summary = "Get GeoLocation By IPS Priority", description = "Get GeoLocation By IPS")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result getGeoLocationByIpsPriority(@Parameter(name = "ip", required = true) String ip) {
        try {
            return new Result().setDate(geoLocationService.getLocationByIps("test", "test", ip)).success();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @VisibleForTesting
    @PostMapping("/geo_translate")
    @Operation(summary = "Translate Method", description = "Translate Method")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result geoTranslate(@Parameter(name = "name", required = true) String name, @Parameter(name = "locationType") Integer locationType) {
        try {
            List<String> nameList = Arrays.asList(name.split(","));
            for (String item : nameList) {
                geoLocationTranslateService.translate(item, LocationType.fromCode(locationType), null, null);
            }
            return new Result().success();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @VisibleForTesting
    @PostMapping("/geo_location/compare_country_reference")
    @Operation(summary = "Compare country reference table with database",
            description = "Upload country reference Excel, extract englishName, countryCode, chineseName columns, " +
                    "compare with geo_location_info table, return inconsistent rows with matched key_name and inconsistent fields")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result compareCountryReference(@Parameter(description = "Country reference table Excel file") @RequestPart("file") MultipartFile file) {
        try {
            List<CountryReferenceDTO> rows = CountryReferenceExcelParser.parse(file);
            List<CountryCompareResultItem> inconsistent = geoLocationCompareService.findInconsistentCountries(rows);
            return new Result().setDate(inconsistent).success();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @GetMapping("/geo_location/ipinfo_query_status")
    @Operation(summary = "Get IpInfo query status", description = "Get current ipInfoQueryEnabled flag and disabled YearMonth")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result getIpInfoQueryStatus() {
        try {
            return new Result().setDate(geoLocationService.getIpInfoQueryStatus()).success();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @PostMapping("/geo_location/ipinfo_query_enabled")
    @Operation(summary = "Set IpInfo query enabled/disabled", description = "Manually enable or disable IpInfo API query. " +
            "Set enabled=true to re-enable, enabled=false to disable.")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result setIpInfoQueryEnabled(@Parameter(name = "enabled", required = true, description = "true=enable, false=disable") Boolean enabled) {
        try {
            geoLocationService.setIpInfoQueryEnabled(enabled);
            return new Result().setDate(geoLocationService.getIpInfoQueryStatus()).success();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    @PostMapping("/geo_location/clear_all")
    @Operation(summary = "Clear geo_location cache and/or data",
            description = "Clear geo_location cache and/or database data. " +
                    "locationType: 0=COUNTRY, 1=REGION, 2=CITY, null=all types. " +
                    "keyName: specific keyword, null/empty=all keywords. " +
                    "deleteRedis: true/false, default true. " +
                    "deleteDatabase: true/false, default true. " +
                    "If all parameters are empty, delete all records.")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public Result clearAllGeoLocationCacheAndData(
            @Parameter(description = "Location type: 0=COUNTRY, 1=REGION, 2=CITY, null=all") Integer locationType,
            @Parameter(description = "Key name (keyword), null/empty=all") String keyName,
            @Parameter(description = "Delete Redis cache, default true") Boolean deleteRedis,
            @Parameter(description = "Delete database data, default true") Boolean deleteDatabase) {
        try {
            GeoLocationClearRequest request = new GeoLocationClearRequest();
            request.setLocationType(locationType);
            request.setKeyName(keyName);
            request.setDeleteRedis(deleteRedis == null || deleteRedis);
            request.setDeleteDatabase(deleteDatabase == null || deleteDatabase);
            int count = geoLocationTranslateService.clearGeoLocationData(request);
            return new Result().setDate(count).success();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }
}
