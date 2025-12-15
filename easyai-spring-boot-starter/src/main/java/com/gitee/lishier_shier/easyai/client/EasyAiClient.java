package com.gitee.lishier_shier.easyai.client;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 *
 * @title: EasyAiClient
 * @Author LX
 * @Date: 2025/12/12 0:14
 * @Version 1.0
 */
public interface EasyAiClient {

    /**
     * 简单的问答
     * @param question 用户问题
     * @return AI 回答
     */
    String chat(String question);

    /**
     * 带系统提示的对话
     * @param systemPrompt 系统提示
     * @param userMessage 用户消息
     * @return AI 回答
     */
    String chat(String systemPrompt, String userMessage);

    /**
     * 流式响应
     * @param question 用户问题
     * @return AI 回答
     */
     Flux<String> chatStream(String question);

    /**
     * 带系统提示的流式响应
     * @param systemPrompt 系统提示
     * @param userMessage 用户消息
     * @return AI 回答
     */
    Flux<String> chatStream(String systemPrompt, String userMessage);

    /**
     * 获取原始 ChatClient（供高级用户使用）
     */
    ChatClient getChatClient();
}
