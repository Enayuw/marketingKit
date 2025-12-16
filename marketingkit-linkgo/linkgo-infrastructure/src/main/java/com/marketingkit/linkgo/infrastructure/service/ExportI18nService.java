package com.marketingkit.linkgo.infrastructure.service;

import com.marketingkit.linkgo.infrastructure.db.mapper.ExportI18nConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Export I18n Service
 * Provides internationalization support for export functionality
 */
@Slf4j
@Service
public class ExportI18nService {

    @Autowired
    private ExportI18nConfigMapper exportI18nConfigMapper;

    // Cache for configurations
    private final ConcurrentHashMap<String, Map<String, String>> configCache = new ConcurrentHashMap<>();

    /**
     * Initialize cache on startup
     */
    @PostConstruct
    public void initCache() {
        loadConfigurations("zh");
        loadConfigurations("en");
        log.info("Export I18n configurations loaded successfully");
    }

    /**
     * Load configurations for specific language
     * @param language Language code
     */
    private void loadConfigurations(String language) {
        try {
            List<Map<String, String>> configs = exportI18nConfigMapper.selectConfigByLanguage(language);
            Map<String, String> configMap = new HashMap<>();
            for (Map<String, String> config : configs) {
                configMap.put(config.get("keyName"), config.get("value"));
            }
            configCache.put(language, configMap);
        } catch (Exception e) {
            log.error("Failed to load configurations for language: {}", language, e);
        }
    }

    /**
     * Get configuration value by language and key
     * @param language Language code
     * @param key Configuration key
     * @return Configuration value
     */
    public String getValue(String language, String key) {
        Map<String, String> configMap = configCache.get(language);
        if (configMap == null) {
            // Fallback to English if language not found
            configMap = configCache.get("en");
        }
        
        String value = configMap != null ? configMap.get(key) : null;
        if (value == null) {
            log.warn("Configuration not found for language: {}, key: {}", language, key);
            return key; // Return key as fallback
        }
        return value;
    }

    /**
     * Get export filename
     * @param language Language code
     * @return Filename
     */
    public String getFilename(String language) {
        return getValue(language, "export.filename");
    }

    /**
     * Get header text
     * @param field Field name
     * @param language Language code
     * @return Header text
     */
    public String getHeader(String field, String language) {
        return getValue(language, "export.header." + field);
    }

    /**
     * Get field value
     * @param field Field name
     * @param language Language code
     * @return Field value
     */
    public String getFieldValue(String field, String language) {
        return getValue(language, "export.field." + field);
    }

    /**
     * Refresh cache for specific language
     * @param language Language code
     */
    public void refreshCache(String language) {
        loadConfigurations(language);
        log.info("Cache refreshed for language: {}", language);
    }

    /**
     * Refresh all caches
     */
    public void refreshAllCache() {
        configCache.clear();
        initCache();
        log.info("All caches refreshed");
    }
} 