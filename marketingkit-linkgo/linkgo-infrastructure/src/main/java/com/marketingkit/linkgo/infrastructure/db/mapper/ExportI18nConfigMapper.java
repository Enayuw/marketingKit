package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.ExportI18nConfigPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Export I18n Configuration Mapper
 */
@Mapper
public interface ExportI18nConfigMapper extends BaseMapper<ExportI18nConfigPO> {

    /**
     * Get all configurations by language
     * @param language Language code
     * @return Configuration map
     */
    List<Map<String, String>> selectConfigByLanguage(@Param("language") String language);

    /**
     * Get configuration value by language and key
     * @param language Language code
     * @param keyName Configuration key
     * @return Configuration value
     */
    String selectValueByLanguageAndKey(@Param("language") String language, @Param("keyName") String keyName);
} 