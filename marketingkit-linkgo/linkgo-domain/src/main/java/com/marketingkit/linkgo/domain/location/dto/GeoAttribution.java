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

    /**
     * Country Code
     */
    private String countryCode;

    /**
     * Country
     */
    private String country;

    /**
     * Region
     */
    private String region;

    /**
     * City
     */
    private String city;

}
