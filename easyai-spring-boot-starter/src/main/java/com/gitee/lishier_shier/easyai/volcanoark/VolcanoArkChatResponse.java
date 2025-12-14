package com.gitee.lishier_shier.easyai.volcanoark;

import com.volcengine.ark.runtime.model.CompletionTokensDetails;
import com.volcengine.ark.runtime.model.PromptTokensDetails;
import com.volcengine.ark.runtime.model.Usage;
import lombok.Data;

import java.util.List;

/**
 * 火山方舟响应DTO
 * @title: VolcanoArkChatResponse
 * @Author LX
 * @Date: 2025/12/13 14:27
 * @Version 1.0
 */
@Data
public class VolcanoArkChatResponse {
    /**
     * 响应选项
     */
    private List<Choice> choices;
    private Long created;
    /**
     * 请求ID
     */
    private String id;
    private String model;
    private String serviceTier;
    private String object;
    /**
     * 用量信息
     */
    private Usage usage;


    @Data
    public static class Choice {
        private Message message;
        private String finishReason;
        private Integer index;
    }

    @Data
    public static class Message {
        private String role;
        private String content;
    }
}
