package com.marketingkit.linkgo.domain.linkrule.enums;

/**
 * Short domain type enum
 *
 * @author Hua Qiang
 * @date 2025/10/24 17:06
 */
public enum ShortDomainTypeEnum {



    SHORT_LINK_DOMAIN((byte) 1,"short link domain"),
    TRANSIT_DOMAIN((byte) 2,"transit domain"),
    ;

    /**
     * 2025/10/24 17:20
     * vale : 1 short link domain, 2 transit domain
     */
    private byte value;

    /**
     * 2025/10/24 17:21
     * desc
     */
    private String desc;

    ShortDomainTypeEnum(byte value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public byte getValue() {
        return value;
    }

    public void setValue(byte value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
