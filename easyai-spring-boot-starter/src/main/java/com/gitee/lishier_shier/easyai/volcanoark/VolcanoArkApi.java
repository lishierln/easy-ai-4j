package com.gitee.lishier_shier.easyai.volcanoark;

import com.gitee.lishier_shier.easyai.exception.AiExceptionUtils;
import com.gitee.lishier_shier.easyai.properties.EasyAiVolcanoArkProperties;
import com.volcengine.ark.runtime.model.completion.chat.*;
import com.volcengine.ark.runtime.service.ArkService;
import io.reactivex.Flowable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 火山方舟API封装
 * @title: VolcanoArkApi
 * @Author LX
 * @Date: 2025/12/13 14:24
 * @Version 1.0
 */
@Slf4j
public class VolcanoArkApi {
    private final ArkService arkService;
    private final EasyAiVolcanoArkProperties properties;
    private static final String PLATFORM = "VOLCANO_ARK";

    public VolcanoArkApi(EasyAiVolcanoArkProperties properties) {
        this.properties = properties;

        // 初始化前校验API Key
        if (properties.getApiKey() == null || properties.getApiKey().trim().isEmpty()) {
            throw AiExceptionUtils.authError(PLATFORM, "API Key不能为空");
        }

        // 初始化官方SDK客户端
        this.arkService = ArkService.builder()
                .apiKey(properties.getApiKey())
                .timeout(Duration.ofMinutes(properties.getTimeout()))
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    /**
     * 非流式调用（入参为官方SDK的ChatCompletionRequest）
     */
    public ChatCompletionResult chatCompletion(ChatCompletionRequest request) {
        try {
            // 构建最终请求（补充默认值+对齐官方配置）
            ChatCompletionRequest finalRequest = buildFinalRequest(request, false);
            // 调用官方非流式接口（和官方示例一致）
            ChatCompletionResult response = arkService.createChatCompletion(finalRequest);
            log.info("火山方舟非流式调用成功，模型：{}", response.getModel());
            return response;
        } catch (Exception e) {
            log.error("火山方舟非流式调用异常", e);
            throw wrapVolcanoException(e);
        }
    }

    /**
     * 流式调用（兼容SDK版本 + 统一异常）
     */
    public Flowable<ChatCompletionChunk> streamChatCompletion(ChatCompletionRequest request) {
        try {
            return arkService.streamChatCompletion(request)
                    .doOnError(throwable -> {
                        log.error("流式SDK调用异常", throwable);
                    })
                    // 补充：异常时返回空Flowable，避免上游抛异常导致NPE
                    .onErrorReturn(throwable -> {
                        log.error("SDK流式调用异常，返回空分块", throwable);
                        // 创建空的ChatCompletionChunk，避免下游NPE
                        com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChunk emptyChunk = new com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChunk();
                        emptyChunk.setChoices(new ArrayList<>());
                        return emptyChunk;
                    });
        } catch (Exception e) {
            log.error("流式请求初始化异常", e);
            // 异常时返回空Flowable，而非error Flowable
            return io.reactivex.Flowable.empty();
        }
    }
    /**
     * 构建最终请求参数（兼容深度思考模型）
     */
    private ChatCompletionRequest buildFinalRequest(ChatCompletionRequest request, boolean stream) {
        return ChatCompletionRequest.builder()
                .model(request.getModel() == null ? properties.getModel() : request.getModel())
                .messages(request.getMessages())
                .temperature(request.getTemperature() == null ? properties.getTemperature().floatValue() : request.getTemperature())
                .maxTokens(request.getMaxTokens() == null ? properties.getMaxTokens() : request.getMaxTokens())
                .stream(stream)
                // 深度思考模型专属配置（可选）
//                .topP(properties.getTopP() == null ? 0.9f : properties.getTopP().floatValue())
                .build();
    }

    /**
     * Spring AI Message → 官方ChatMessage（支持思维链解析）
     */
    public List<ChatMessage> convertToSdkMessages(List<Message> springAiMessages) {
        List<ChatMessage> messages = new ArrayList<>();
        // 兼容官方示例的SYSTEM/USER角色转换
        for (Message msg : springAiMessages) {
            ChatMessageRole role = switch (msg.getMessageType()) {
                case SYSTEM -> ChatMessageRole.SYSTEM;
                case USER -> ChatMessageRole.USER;
                case ASSISTANT -> ChatMessageRole.ASSISTANT;
                default -> ChatMessageRole.USER;
            };
            messages.add(ChatMessage.builder()
                    .role(role)
                    .content(msg.getText())
                    .build());
        }
        return messages;
    }

    /**
     * 统一异常封装（复用AiExceptionUtils）
     */
    private RuntimeException wrapVolcanoException(Exception e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (msg.contains("Unauthorized") || msg.contains("401")) {
            return AiExceptionUtils.authError(PLATFORM, "API Key无效/过期或权限不足");
        } else if (msg.contains("Bad Request") || msg.contains("400")) {
            return AiExceptionUtils.paramError(PLATFORM, "请求参数", msg);
        } else if (msg.contains("500") || msg.contains("Server Error")) {
            return AiExceptionUtils.serverError(PLATFORM, "未知RequestId", msg);
        } else if (msg.contains("Timeout") || msg.contains("超时")) {
            return AiExceptionUtils.timeoutError(PLATFORM, properties.getTimeout(), properties.getModel());
        } else {
            return AiExceptionUtils.unknownError(PLATFORM, e);
        }
    }

    public ChatCompletionRequest buildOfficialRequest(List<ChatMessage> messages) {
        return ChatCompletionRequest.builder()
                .model(properties.getModel())
                .messages(messages)
                .stream(true)
                .thinking(new ChatCompletionRequest.ChatCompletionRequestThinking("disabled")) // 官方思维链配置
                .build();
    }

    // 暴露原生ArkService（供特殊场景直接调用）
    public ArkService getArkService() {
        return arkService;
    }

}