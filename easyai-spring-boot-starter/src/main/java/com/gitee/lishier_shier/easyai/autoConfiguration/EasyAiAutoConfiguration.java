package com.gitee.lishier_shier.easyai.autoConfiguration;

import com.gitee.lishier_shier.easyai.client.EasyAiClient;
import com.gitee.lishier_shier.easyai.client.impl.DefaultEasyAiClient;
import com.gitee.lishier_shier.easyai.exception.AiExceptionUtils;
import com.gitee.lishier_shier.easyai.properties.EasyAiOpenAiProperties;
import com.gitee.lishier_shier.easyai.properties.EasyAiProperties;
import com.gitee.lishier_shier.easyai.properties.EasyAiVolcanoArkProperties;
import com.gitee.lishier_shier.easyai.volcanoark.VolcanoArkApi;
import com.gitee.lishier_shier.easyai.volcanoark.VolcanoArkChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * 多平台适配的自动配置
 * @title: EasyAiAutoConfiguration
 * @Author LX
 * @Date: 2025/12/12 0:38
 * @Version 1.0
 */
@Configuration
@ConditionalOnClass(ChatClient.class)
@EnableConfigurationProperties(EasyAiProperties.class)
@Import({EasyAiEncodingFilterConfig.class, EasyAiWebMvcConfig.class})
@ConditionalOnProperty(prefix = "easy-ai", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EasyAiAutoConfiguration {

    // ========== OpenAI 配置 ==========
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "easy-ai", name = "platform", havingValue = "OPENAI", matchIfMissing = true)
    public OpenAiChatModel openAiChatModel(EasyAiProperties properties) {
        EasyAiOpenAiProperties openai = properties.getOpenai();
        // 1. 校验API Key
        if (openai.getApiKey() == null || openai.getApiKey().trim().isEmpty()) {
            throw AiExceptionUtils.configError("OPENAI", "easy-ai.openai.api-key", "API Key不能为空");
        }
        // 2. 校验base-url
        if (openai.getBaseUrl() == null || !openai.getBaseUrl().startsWith("http")) {
            throw AiExceptionUtils.configError("OPENAI", "easy-ai.openai.base-url", "必须是HTTP/HTTPS地址");
        }
        // 3. 校验超时参数
        if (openai.getTimeout() <= 0 || openai.getTimeout() > 300) {
            throw AiExceptionUtils.configError("OPENAI", "easy-ai.openai.timeout", "超时时间需在1-300秒之间");
        }

        String apiKey = properties.getOpenai().getApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("请配置 easy-ai.openai.api-key 属性");
        }

        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(properties.getOpenai().getBaseUrl())
                .apiKey(apiKey)
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(properties.getOpenai().getModel())
                .temperature(properties.getOpenai().getTemperature())
                .maxTokens(properties.getOpenai().getMaxTokens())
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(options)
                .build();
    }

    // ========== 火山方舟 配置 ==========
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "easy-ai", name = "platform", havingValue = "VOLCANO_ARK")
    public VolcanoArkApi volcanoArkApi(EasyAiProperties properties) {
        EasyAiVolcanoArkProperties volcanoArk = properties.getVolcanoArk();
        if (volcanoArk.getApiKey() == null || volcanoArk.getApiKey().trim().isEmpty()) {
            throw AiExceptionUtils.authError("VOLCANO_ARK", "API Key不能为空");
        }
        if (!volcanoArk.getBaseUrl().endsWith("/chat/completions")) {
            throw AiExceptionUtils.configError("VOLCANO_ARK", "easy-ai.volcano-ark.base-url", "必须以/chat/completions结尾");
        }

        String apiKey = properties.getVolcanoArk().getApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("请配置 easy-ai.volcano-ark.api-key 属性");
        }
        return new VolcanoArkApi(properties.getVolcanoArk());
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "easy-ai", name = "platform", havingValue = "VOLCANO_ARK")
    public VolcanoArkChatModel volcanoArkChatModel(VolcanoArkApi volcanoArkApi, EasyAiProperties properties) {
        return new VolcanoArkChatModel(volcanoArkApi, properties.getVolcanoArk());
    }

    // ========== 通用 ChatClient ==========
    @Bean
    @ConditionalOnMissingBean
    public ChatClient chatClient(EasyAiProperties properties) {
        // 根据平台动态获取ChatModel
        Object chatModel = switch (properties.getPlatform()) {
            case OPENAI -> openAiChatModel(properties);
            case VOLCANO_ARK -> volcanoArkChatModel(volcanoArkApi(properties), properties);
            default -> throw new IllegalArgumentException("不支持的平台：" + properties.getPlatform());
        };
        return ChatClient.builder((ChatModel) chatModel).build();
    }

    @Bean
    @ConditionalOnMissingBean
    public EasyAiClient easyAiClient(ChatClient chatClient) {
        return new DefaultEasyAiClient(chatClient);
    }
}
