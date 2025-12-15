package com.gitee.lishier_shier.easyai.volcanoark;

import com.gitee.lishier_shier.easyai.properties.EasyAiVolcanoArkProperties;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChoice;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionResult;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 火山方舟ChatModel
 * @title: DefaultEasyAiClient
 * @Author LX
 * @Date: 2025/12/12 22:27
 * @Version 1.0
 */
@Slf4j
public class VolcanoArkChatModel implements ChatModel {
    private final VolcanoArkApi volcanoArkApi;
    private final EasyAiVolcanoArkProperties properties;

    public VolcanoArkChatModel(VolcanoArkApi volcanoArkApi, EasyAiVolcanoArkProperties properties) {
        this.volcanoArkApi = volcanoArkApi;
        this.properties = properties;
    }

    //实现ChatModel接口
    @NotNull
    @Override
    public ChatResponse call(Prompt prompt) {
        // 1. 转换Spring AI Prompt为官方SDK请求（包含SYSTEM/USER角色，对齐官方示例）
        ChatCompletionRequest sdkRequest = buildSdkRequest(prompt, false);
        // 2. 调用官方非流式接口
        ChatCompletionResult sdkResponse = volcanoArkApi.chatCompletion(sdkRequest);
        // 3. 转换为Spring AI标准响应（包含思维链+元数据）
        return convertToSpringAiResponse(sdkResponse);
    }

    // 流式调用
    @NotNull
    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        List<ChatMessage> sdkMessages = volcanoArkApi.convertToSdkMessages(prompt.getInstructions());
        ChatCompletionRequest request = volcanoArkApi.buildOfficialRequest(sdkMessages);

        return Flux.from(
                        volcanoArkApi.streamChatCompletion(request)
                                // flatMap：空分块返回空Flowable，有效分块返回单元素Flowable
                                .flatMap(chunk -> {
                                    // 1. 逐层判空，校验分块有效性
                                    if (chunk.getChoices() == null || chunk.getChoices().isEmpty()) {
                                        return io.reactivex.Flowable.empty(); // 空分块返回空Flowable
                                    }
                                    com.volcengine.ark.runtime.model.completion.chat.ChatCompletionChoice choice = chunk.getChoices().get(0);
                                    if (choice == null || choice.getMessage() == null) {
                                        return io.reactivex.Flowable.empty(); // 空分块返回空Flowable
                                    }
                                    // 2. 安全获取并处理内容
                                    Object contentObj = choice.getMessage().getContent();
                                    String content = contentObj != null ? contentObj.toString().trim() : "";
                                    if (content.isEmpty()) {
                                        return io.reactivex.Flowable.empty(); // 空内容返回空Flowable
                                    }
                                    // 3. 有效分块：封装为ChatResponse并返回单元素Flowable
                                    Generation generation = new Generation(new AssistantMessage(content));
                                    ChatResponse chatResponse = new ChatResponse(List.of(generation));
                                    return io.reactivex.Flowable.just(chatResponse);
                                })
                ).subscribeOn(Schedulers.boundedElastic())
                // 补充：处理流式异常，避免响应提交后报错
                .doOnError(e -> log.error("流式处理异常", e))
                .onErrorResume(e -> {
                    log.error("流式调用异常，降级返回空响应", e);
                    return Flux.empty(); // 异常时返回空Flux，避免响应提交后报错
                });
    }

    /**
     * 构建SDK请求（非流式/流式通用，对齐官方示例）
     */
    private ChatCompletionRequest buildSdkRequest(Prompt prompt, boolean stream) {
        List<ChatMessage> sdkMessages = volcanoArkApi.convertToSdkMessages(prompt.getInstructions());
        // 完全对齐官方示例的请求构建方式（包含thinking配置）
        return ChatCompletionRequest.builder()
                .model(properties.getModel())
                .messages(sdkMessages)
                .temperature(properties.getTemperature() != null ? properties.getTemperature() : 0.7f)
                .maxTokens(properties.getMaxTokens() != null ? properties.getMaxTokens() : 2048)
                .stream(stream)
                .thinking(new ChatCompletionRequest.ChatCompletionRequestThinking("disabled")) // 官方示例的thinking配置
                .build();
    }

    /**
     * 转换为Spring AI响应（非流式核心，包含思维链+元数据）
     */
    private ChatResponse convertToSpringAiResponse(ChatCompletionResult sdkResponse) {
        List<Generation> generations = new ArrayList<>();
        if (sdkResponse.getChoices() != null && !sdkResponse.getChoices().isEmpty()) {
            generations = sdkResponse.getChoices().stream()
                    .map(choice -> {
                        ChatMessage message = choice.getMessage();
                        // 构建响应内容（包含思维链+回答内容，对齐深度思考模型）
                        StringBuilder content = new StringBuilder();
                        // 1. 拼接思维链内容（深度思考模型专属）
                        if (message.getReasoningContent() != null && !message.getReasoningContent().isEmpty()) {
                            content.append(message.getReasoningContent());
                        }
                        // 2. 拼接回答内容
                        if (message.getContent() != null) {
                            content.append(message.getContent());
                        }
                        // 3. 构建Spring AI标准元数据
                        // 1. 构建扩展元数据（包含model+思维链等）
                        Map<String, Object> extendedMetadata = buildExtendedMetadata(message);
                        extendedMetadata.put("model", sdkResponse.getModel()); // 模型信息放入扩展元数据

                        // 2. 正确构建ChatGenerationMetadata（仅使用接口定义的方法）
                        ChatGenerationMetadata metadata = ChatGenerationMetadata.builder()
                                .finishReason(choice.getFinishReason() != null ? choice.getFinishReason().toString() : null) // 接口原生方法
                                .metadata(extendedMetadata) // 扩展元数据（包含model+reasoningContent）
                                .build();

                        // 3. 封装为Spring AI Generation
                        return new Generation(new AssistantMessage(content.toString()), metadata);
                    })
                    .collect(Collectors.toList());
        }
        return new ChatResponse(generations);
    }

    /**
     * 构建扩展元数据（保留思维链等自定义字段）
     */
    private Map<String, Object> buildExtendedMetadata(ChatMessage message) {
        Map<String, Object> extendedMetadata = new HashMap<>();
        extendedMetadata.put("reasoningContent", message.getReasoningContent());
        extendedMetadata.put("role", message.getRole() != null ? message.getRole().toString() : null);
        return extendedMetadata;
    }
}