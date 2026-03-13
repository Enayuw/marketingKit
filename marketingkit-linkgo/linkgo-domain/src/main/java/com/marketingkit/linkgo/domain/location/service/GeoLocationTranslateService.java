package com.marketingkit.linkgo.domain.location.service;

import com.marketingkit.linkgo.domain.location.dto.GeoLocationClearRequest;
import com.marketingkit.linkgo.domain.location.dto.GeoLocationInfo;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import org.springframework.stereotype.Service;

@Service
public interface GeoLocationTranslateService {

    GeoLocationInfo translate(String location, LocationType locationType, String country, String region);

    /**
     * Clear geo_location cache and/or data based on request parameters
     * - If locationType and keyName are both null/empty, delete all
     * - Can choose to delete only Redis cache or only database data
     *
     * @param request Clear request parameters
     * @return Number of records affected
     */
    int clearGeoLocationData(GeoLocationClearRequest request);

}
