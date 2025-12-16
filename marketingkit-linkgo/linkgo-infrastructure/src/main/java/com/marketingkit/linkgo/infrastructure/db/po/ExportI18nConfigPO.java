package com.marketingkit.linkgo.infrastructure.db.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Export I18n Configuration PO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("export_i18n_config")
public class ExportI18nConfigPO {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * Language code: zh-Chinese, en-English
     */
    private String language;

    /**
     * Configuration key name
     */
    private String keyName;

    /**
     * Configuration value
     */
    private String value;

    /**
     * Description
     */
    private String description;

    /**
     * Create time
     */
    private LocalDateTime createTime;

    /**
     * Update time
     */
    private LocalDateTime updateTime;
} 