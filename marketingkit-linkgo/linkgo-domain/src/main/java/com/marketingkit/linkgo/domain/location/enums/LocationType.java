package com.marketingkit.linkgo.domain.location.enums;

public enum LocationType {

    COUNTRY(0, "country"),
    REGION(1, "region"),
    CITY(2, "city");

    private Integer code;
    private String type;


    LocationType(Integer code, String type) {
        this.code = code;
        this.type = type;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public static LocationType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (LocationType t : values()) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

}
