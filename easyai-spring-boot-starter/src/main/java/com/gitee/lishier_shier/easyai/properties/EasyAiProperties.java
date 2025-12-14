package com.gitee.lishier_shier.easyai.properties;

import com.gitee.lishier_shier.easyai.enums.PlatformType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 根配置：选择AI平台
 * @title: EasyAiProperties
 * @Author LX
 * @Date: 2025/12/12 21:57
 * @Version 1.0
 */
@Data
@ConfigurationProperties(prefix = "easy-ai")
public class EasyAiProperties {
    /**
     * 是否启用 EasyAI
     */
    private boolean enabled = true;

    /**
     * AI平台类型（openai/volcano_ark）
     */
    private PlatformType platform = PlatformType.OPENAI;

    /**
     * OpenAI专属配置
     */
    private EasyAiOpenAiProperties openai = new EasyAiOpenAiProperties();

    /**
     * 火山方舟专属配置
     */
    private EasyAiVolcanoArkProperties volcanoArk = new EasyAiVolcanoArkProperties();
}