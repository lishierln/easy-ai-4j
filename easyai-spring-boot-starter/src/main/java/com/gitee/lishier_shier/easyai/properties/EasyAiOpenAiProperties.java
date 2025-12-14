package com.gitee.lishier_shier.easyai.properties;

import lombok.Data;

/**
 * OpenAI专属配置
 * @title: EasyAiOpenAiProperties
 * @Author LX
 * @Date: 2025/12/13 14:19
 * @Version 1.0
 */
@Data
public class EasyAiOpenAiProperties {
    /**
     * OpenAI API Key
     */
    private String apiKey;

    /**
     * 基础URL，默认：https://api.deepseek.com
     */
    private String baseUrl = "https://api.deepseek.com";

    /**
     * 默认模型
     */
    private String model = "deepseek-reasoner";

    /**
     * 温度参数
     */
    private Double temperature = 0.7;

    /**
     * 最大 tokens
     */
    private Integer maxTokens = 2000;

    /**
     * 超时时间（秒）
     */
    private Integer timeout = 60;
}
