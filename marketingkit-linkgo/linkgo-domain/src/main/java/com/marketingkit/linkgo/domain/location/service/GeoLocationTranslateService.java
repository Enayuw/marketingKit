package com.marketingkit.linkgo.domain.location.service;

import com.marketingkit.linkgo.domain.location.dto.GeoLocationInfo;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import org.springframework.stereotype.Service;

@Service
public interface GeoLocationTranslateService {

    GeoLocationInfo translate(String location, LocationType locationType, String country, String region);

}
