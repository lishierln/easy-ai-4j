package com.gitee.lishier_shier.easyai.client.impl;

import com.gitee.lishier_shier.easyai.client.EasyAiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import reactor.core.publisher.Flux;

/**
 *
 * @title: DefaultEasyAiClient
 * @Author LX
 * @Date: 2025/12/12 22:27
 * @Version 1.0
 */
@RequiredArgsConstructor
public class DefaultEasyAiClient implements EasyAiClient {

    private final ChatClient chatClient;

    @Override
    public String chat(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    @Override
    public String chat(String systemPrompt, String userMessage) {
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .call()
                .content();
    }

    @Override
    public Flux<String> chatStream(String question) {
        return chatClient.prompt()
                .user(question)
                .stream()
                .content();
    }

    @Override
    public Flux<String> chatStream(String systemPrompt, String userMessage) {
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .stream()
                .content();
    }


    @Override
    public ChatClient getChatClient() {
        return chatClient;
    }
}