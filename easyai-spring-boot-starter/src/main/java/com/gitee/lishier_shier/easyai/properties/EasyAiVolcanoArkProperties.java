package com.gitee.lishier_shier.easyai.properties;

import lombok.Data;

/**
 * 火山方舟专属配置
 * @title: EasyAiVolcanoArkProperties
 * @Author LX
 * @Date: 2025/12/13 14:21
 * @Version 1.0
 */
@Data
public class EasyAiVolcanoArkProperties {
    /**
     * 火山方舟API Key
     */
    private String apiKey;

    /**
     * 基础URL，默认：https://ark.cn-beijing.volces.com/api/v3/chat/completions
     */
    private String baseUrl = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";

    /**
     * 默认模型
     */
    private String model = "doubao-1-5-pro-32k-250115";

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
