package com.marketingkit.linkgo.domain.location.dto;

import lombok.Data;

/**
 * @ClassName GeoLiteCityBlock
 * @Date 2025/10/28
 */
@Data
public class GeoLiteCityBlock {

    private String network;
    private Long geonameId;
    private Long registeredCountryGeonameId;
    private Long representedCountryGeonameId;
    private Boolean isAnonymousProxy;
    private Boolean isSatelliteProvider;
    private String postalCode;
    private Double latitude;
    private Double longitude;
    private Integer accuracyRadius;

    private Long startIp;
    private Long endIp;

    /**
     * Calculate start and end IP addresses based on CIDR network format
     */
    public void calculateIpRange() {
        if (network == null || network.trim().isEmpty()) {
            return;
        }

        try {
            String[] parts = network.split("/");
            if (parts.length != 2) {
                return;
            }

            String ipAddress = parts[0];
            int prefixLength = Integer.parseInt(parts[1]);

            // Convert IP address to long integer
            long ip = ipToLong(ipAddress);

            // Calculate subnet mask
            long mask = (0xFFFFFFFFL << (32 - prefixLength)) & 0xFFFFFFFFL;

            // Calculate network address (start IP)
            this.startIp = ip & mask;

            // Calculate broadcast address (end IP)
            this.endIp = this.startIp | (~mask & 0xFFFFFFFFL);

        } catch (Exception e) {
            // Set to null when conversion fails
            this.startIp = null;
            this.endIp = null;
        }
    }

    /**
     * Convert IP address string to long integer
     * @param ip IP address string
     * @return Long integer IP address
     */
    private long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid IP address format: " + ip);
        }

        long result = 0;
        for (int i = 0; i < 4; i++) {
            int octet = Integer.parseInt(parts[i]);
            if (octet < 0 || octet > 255) {
                throw new IllegalArgumentException("Invalid IP address octet: " + octet);
            }
            result |= ((long) octet) << (8 * (3 - i));
        }

        return result & 0xFFFFFFFFL;
    }

}
