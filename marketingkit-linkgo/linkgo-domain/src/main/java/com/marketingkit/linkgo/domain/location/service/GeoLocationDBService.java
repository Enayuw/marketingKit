package com.marketingkit.linkgo.domain.location.service;

import com.marketingkit.linkgo.domain.location.dto.GeoLiteCityLocation;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import org.springframework.stereotype.Service;


@Service
public interface GeoLocationDBService {

    void importGeoLite2CityData(String locationsFilePath, String blocksFilePath);

    /**
     * Query geographic location information by IP address
     * @param ipAddress IP address string
     * @return Geographic location information, returns null if not found
     */
    GeoLiteCityLocation getLocationByIp(String ipAddress);

    String translate(LocationType type, String input);

}
