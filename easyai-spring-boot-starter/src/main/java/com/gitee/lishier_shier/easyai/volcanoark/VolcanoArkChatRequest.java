package com.gitee.lishier_shier.easyai.volcanoark;

import lombok.Data;

import java.util.List;

/**
 * 火山方舟请求DTO
 * @title: VolcanoArkChatRequest
 * @Author LX
 * @Date: 2025/12/13 14:26
 * @Version 1.0
 */
@Data
public class VolcanoArkChatRequest {
    /**
     * 模型名称
     */
    private String model;
    /**
     * 消息列表
     */
    private List<Message> messages;
    /**
     * 温度
     */
    private Double temperature;
    /**
     * 最大Token
     */
    private Integer maxTokens;

    @Data
    public static class Message {
        /**
         * 角色：user/assistant/system
         */
        private String role;
        /**
         * 内容
         */
        private String content;
    }
}
