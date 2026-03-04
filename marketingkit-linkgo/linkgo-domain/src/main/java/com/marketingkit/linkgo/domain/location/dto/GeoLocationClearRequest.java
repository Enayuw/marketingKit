package com.marketingkit.linkgo.domain.location.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request parameters for clearing geo_location cache and data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeoLocationClearRequest {

    /**
     * Location type: 0=COUNTRY, 1=REGION, 2=CITY. If null, match all types.
     */
    private Integer locationType;

    /**
     * Key name (keyword) to match. If null or empty, match all key names.
     */
    private String keyName;

    /**
     * Whether to delete Redis cache. Default true.
     */
    private Boolean deleteRedis = true;

    /**
     * Whether to delete database data. Default true.
     */
    private Boolean deleteDatabase = true;
}
