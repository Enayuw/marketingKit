package com.marketingkit.linkgo.domain.location.dto;

import lombok.Data;

/**
 * @ClassName GeoLiteCityLocation
 * @Date 2025/10/28
 */
@Data
public class GeoLiteCityLocation {

    private Long geonameId;
    private String localeCode;
    private String continentCode;
    private String continentName;
    private String countryIsoCode;
    private String countryName;
    private String subdivision1IsoCode;
    private String subdivision1Name;
    private String subdivision2IsoCode;
    private String subdivision2Name;
    private String cityName;
    private String metroCode;
    private String timeZone;
    private Boolean isInEuropeanUnion;

}
