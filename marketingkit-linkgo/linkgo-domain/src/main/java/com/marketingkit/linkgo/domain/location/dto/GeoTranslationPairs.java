package com.marketingkit.linkgo.domain.location.dto;

/**
 * @ClassName GeoLocationTranslation
 * @Date 2025/10/27
 */
public class GeoTranslationPairs {

    private static final long serialVersionUID = 1L;

    /**
     * englishName
     */
    private String englishName;

    /**
     * chineseName
     */
    private String chineseName;

    /**
     * locationType：COUNTRY, PROVINCE, CITY
     */
    private Integer locationType;

    /**
     * locationCode
     */
    private String locationCode;


    public GeoTranslationPairs() {
    }

    public GeoTranslationPairs(String englishName, String chineseName, Integer locationType) {
        this.englishName = englishName;
        this.chineseName = chineseName;
        this.locationType = locationType;
    }

    // Getters and Setters
    public String getEnglishName() {
        return englishName;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getChineseName() {
        return chineseName;
    }

    public void setChineseName(String chineseName) {
        this.chineseName = chineseName;
    }

    public Integer getLocationType() {
        return locationType;
    }

    public void setLocationType(Integer locationType) {
        this.locationType = locationType;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }


    @Override
    public String toString() {
        return "GeoLocationTranslation{" +
                "englishName='" + englishName + '\'' +
                ", chineseName='" + chineseName + '\'' +
                ", locationType=" + locationType +
                ", locationCode='" + locationCode + '\'' +
                '}';
    }

}
