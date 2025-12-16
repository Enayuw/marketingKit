package com.marketingkit.linkgo.domain.location.dto;

import lombok.Data;

/**
 * @ClassName LocationInfo
 * @Date 2025/10/27
 */
@Data
public class LocationInfo {
    private String country;
    private String region;
    private String city;

    public LocationInfo() {}

    public LocationInfo(String country, String region, String city) {
        this.country = country;
        this.region = region;
        this.city = city;
    }

    @Override
    public String toString() {
        return "LocationInfo{" +
                "country='" + country + '\'' +
                ", region='" + region + '\'' +
                ", city='" + city + '\'' +
                '}';
    }
}
