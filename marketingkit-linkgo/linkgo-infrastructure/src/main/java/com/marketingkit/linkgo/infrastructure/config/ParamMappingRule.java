package com.marketingkit.linkgo.infrastructure.config;

import lombok.Data;

import java.util.List;

@Data
public class ParamMappingRule {
    private List<MappingItem> mapping;

    @Data
    public static class MappingItem {
        private String targetKey;
        private String sourceKey;
        private String defaultValue;
        private Integer isMust;
    }
} 