package com.marketingkit.linkgo.infrastructure.db.enums;

/**
 * Data Source Enumeration
 */
public enum DataSourceEnum {

   MARKETING_TIKV(1, "marketing", "marketing data source"),
   MARKETING_DORIS(2, "marketingDoris", "Doris data source"),
   MARKETING_BI(3, "marketingBI", "BI data source"),
   MARKETING_LOG(4, "marketingLog", "Log data source"),
   MARKETING_LINK(5, "marketingLink", "Short link data source");

    DataSourceEnum(Integer code, String sourceCode, String desc) {
        this.code = code;
        this.sourceCode = sourceCode;
        this.desc = desc;
    }

    private Integer code;

    private String sourceCode;

    private String desc;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    /**
     * Get enum by code
     */
    public static DataSourceEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DataSourceEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * Get enum by source code
     */
    public static DataSourceEnum getBySourceCode(String sourceCode) {
        if (sourceCode == null) {
            return null;
        }
        for (DataSourceEnum type : values()) {
            if (type.getSourceCode().equals(sourceCode)) {
                return type;
            }
        }
        return null;
    }

    /**
     * Check if code is valid
     */
    public static boolean isValid(Integer code) {
        return getByCode(code) != null;
    }

    /**
     * Check if source code is valid
     */
    public static boolean isValidSourceCode(String sourceCode) {
        return getBySourceCode(sourceCode) != null;
    }

    /**
     * Get description by code
     */
    public static String getDescByCode(Integer code) {
        DataSourceEnum type = getByCode(code);
        return type != null ? type.getDesc() : null;
    }

    /**
     * Get description by source code
     */
    public static String getDescBySourceCode(String sourceCode) {
        DataSourceEnum type = getBySourceCode(sourceCode);
        return type != null ? type.getDesc() : null;
    }
} 