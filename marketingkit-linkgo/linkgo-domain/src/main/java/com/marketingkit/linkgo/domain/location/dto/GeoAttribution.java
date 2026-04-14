package com.marketingkit.linkgo.domain.location.dto;

import lombok.Data;

/**
 * @ClassName GeoAttribution
 * @Date 2025/10/30
 */
@Data
public class GeoAttribution {

    /**
     * Original Country
     */
    private String originalCountry;

    /**
     * Original Region
     */
    private String originalRegion;

    /**
     * Original City
     */
    private String originalCity;

    private GeoLocationInfo countryInfo;

    private GeoLocationInfo regionInfo;

    private GeoLocationInfo cityInfo;

    private String dataSource;

    public GeoLocationInfo getCountryInfo() {
        if (countryInfo == null) {
            return new GeoLocationInfo();
        }
        return countryInfo;
    }

    public GeoLocationInfo getRegionInfo() {
        if (regionInfo == null) {
            return new GeoLocationInfo();
        }
        return regionInfo;
    }

    public GeoLocationInfo getCityInfo() {
        if (cityInfo == null) {
            return new GeoLocationInfo();
        }
        return cityInfo;
    }

    public String getCountryName() {
        return getCountryInfo().getLocationName();
    }

    public String getCountryCode() {
        return getCountryInfo().getLocationCode();
    }

    public String getRegionName() {
        return getRegionInfo().getLocationName();
    }

    public String getCityName() {
        return getCityInfo().getLocationName();
    }
}
