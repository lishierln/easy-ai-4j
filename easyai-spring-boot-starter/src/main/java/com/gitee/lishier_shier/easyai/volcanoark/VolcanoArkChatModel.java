package com.gitee.lishier_shier.easyai.volcanoark;

import com.gitee.lishier_shier.easyai.properties.EasyAiVolcanoArkProperties;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 火山方舟ChatModel
 * @title: DefaultEasyAiClient
 * @Author LX
 * @Date: 2025/12/12 22:27
 * @Version 1.0
 */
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
        VolcanoArkChatRequest arkRequest = convertToArkRequest(prompt);
        VolcanoArkChatResponse arkResponse = volcanoArkApi.chatCompletion(arkRequest);
        return convertToSpringAiResponse(arkResponse);
    }

    // Prompt → 火山方舟Request
    private VolcanoArkChatRequest convertToArkRequest(Prompt prompt) {
        VolcanoArkChatRequest arkRequest = new VolcanoArkChatRequest();

        arkRequest.setModel(properties.getModel());

        // 消息转换
        List<Message> promptMessages = prompt.getInstructions();
        arkRequest.setMessages(promptMessages
                .stream()
                .map(msg -> {
                    VolcanoArkChatRequest.Message message = new VolcanoArkChatRequest.Message();
                    // 通过Message子类判断角色
                    message.setRole(getRoleByMessageType(msg));
                    message.setContent(msg.getText());
                    return message;
                }).collect(Collectors.toList()));

        // 温度/最大Token
        arkRequest.setTemperature(properties.getTemperature());
        arkRequest.setMaxTokens(properties.getMaxTokens());

        return arkRequest;
    }

    // 火山方舟Response → Spring AI ChatResponse
    private ChatResponse convertToSpringAiResponse(VolcanoArkChatResponse arkResponse) {
        // 构建Generation列表
        List<Generation> generations = new ArrayList<>();
        for (VolcanoArkChatResponse.Choice choice : arkResponse.getChoices()) {
            // 匹配Generation构造函数：仅接受AssistantMessage
            AssistantMessage assistantMsg = new AssistantMessage(choice.getMessage().getContent());
            Generation generation = new Generation(assistantMsg);
            generations.add(generation);
        }

        return new ChatResponse(generations);
    }

    // 通过Message子类精准判断角色
    private String getRoleByMessageType(Message msg) {
        return switch (msg) {
            case UserMessage userMessage -> "user";
            case SystemMessage systemMessage -> "system";
            case AssistantMessage assistantMessage -> "assistant";
            case null, default -> "user"; // 默认角色，兼容所有未知类型
        };
    }
}