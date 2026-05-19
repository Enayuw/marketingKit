package com.marketingkit.linkgo.domain.linkrule.dto;

/**
 * Create task basic data transfer object
 * Contains only basic data after business validation, does not include marketing database related operations such as file name generation
 * 
 * @author system
 * @date 2025/01/17
 */
public class CreateTaskData {

    private String ruleCode;
    private String apiCode;
    private String dataSource;
    private String exportHeaders;
    private String fieldMapping;
    private String queryCondition;
    private Long estimatedRows;
    private String userName;

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getApiCode() {
        return apiCode;
    }

    public void setApiCode(String apiCode) {
        this.apiCode = apiCode;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public String getExportHeaders() {
        return exportHeaders;
    }

    public void setExportHeaders(String exportHeaders) {
        this.exportHeaders = exportHeaders;
    }

    public String getFieldMapping() {
        return fieldMapping;
    }

    public void setFieldMapping(String fieldMapping) {
        this.fieldMapping = fieldMapping;
    }

    public String getQueryCondition() {
        return queryCondition;
    }

    public void setQueryCondition(String queryCondition) {
        this.queryCondition = queryCondition;
    }

    public Long getEstimatedRows() {
        return estimatedRows;
    }

    public void setEstimatedRows(Long estimatedRows) {
        this.estimatedRows = estimatedRows;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String toString() {
        return "CreateTaskData{" +
                "ruleCode='" + ruleCode + '\'' +
                ", apiCode='" + apiCode + '\'' +
                ", dataSource='" + dataSource + '\'' +
                ", exportHeaders='" + exportHeaders + '\'' +
                ", fieldMapping='" + fieldMapping + '\'' +
                ", queryCondition='" + queryCondition + '\'' +
                ", estimatedRows=" + estimatedRows +
                ", userName='" + userName + '\'' +
                '}';
    }
}
