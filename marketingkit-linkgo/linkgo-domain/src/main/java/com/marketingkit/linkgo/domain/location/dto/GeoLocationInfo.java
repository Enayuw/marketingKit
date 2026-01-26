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

    public Integer getLocationType() {
        return locationType != null ? locationType : -1;
    }

    public String getKeyName() {
        return keyName != null ? keyName : "";
    }

    public String getLocationName() {
        return locationName != null ? locationName : "";
    }

    public String getLocationAsciiName() {
        return locationAsciiName != null ? locationAsciiName : "";
    }

    public String getLocationCode() {
        return locationCode != null ? locationCode : "";
    }
}
