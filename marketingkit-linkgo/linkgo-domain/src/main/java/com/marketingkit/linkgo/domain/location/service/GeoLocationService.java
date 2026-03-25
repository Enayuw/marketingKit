package com.marketingkit.linkgo.domain.location.service;

import com.marketingkit.linkgo.domain.location.dto.GeoAttribution;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @ClassName GeoLocationTranslationService
 * @Date 2025/10/27
 */
@Service
public interface GeoLocationService {

    Map<String, GeoAttribution> getLocationByIps(String apiCode, String shortCode, String ip);

    Map<String, Map<String, GeoAttribution>> getLocationByIpsTest(String ip, String type);

    Map<String, Object> getIpInfoQueryStatus();

    void setIpInfoQueryEnabled(boolean enabled);

}
