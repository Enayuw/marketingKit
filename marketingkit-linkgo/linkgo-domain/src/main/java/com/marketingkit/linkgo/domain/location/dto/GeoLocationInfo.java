package com.marketingkit.linkgo.domain.location.dto;

import lombok.Data;

/**
 * @ClassName LocationInfo
 * @Date 2025/10/27
 */
@Data
public class GeoLocationInfo {

    private static final long serialVersionUID = 1L;

    private Integer locationType;
    private String keyName;
    private String locationName;
    private String locationAsciiName;
    private String locationCode;

    public GeoLocationInfo() {
    }

    public GeoLocationInfo(Integer locationType, String keyName) {
        this.locationType = locationType;
        this.keyName = keyName;
    }

    public GeoLocationInfo(Integer locationType, String keyName, String locationName, String locationAsciiName, String locationCode) {
        this.locationType = locationType;
        this.keyName = keyName;
        this.locationName = locationName;
        this.locationAsciiName = locationAsciiName;
        this.locationCode = locationCode;
    }
}
