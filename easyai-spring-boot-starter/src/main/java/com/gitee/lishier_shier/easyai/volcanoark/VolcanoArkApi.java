package com.gitee.lishier_shier.easyai.volcanoark;

import com.gitee.lishier_shier.easyai.exception.AiExceptionUtils;
import com.gitee.lishier_shier.easyai.exception.EasyAiException;
import com.gitee.lishier_shier.easyai.properties.EasyAiVolcanoArkProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * 火山方舟API封装
 * @title: VolcanoArkApi
 * @Author LX
 * @Date: 2025/12/13 14:24
 * @Version 1.0
 */
@Slf4j
public class VolcanoArkApi {
    private final RestClient restClient;
    private final EasyAiVolcanoArkProperties properties;
    private static final String PLATFORM = "VOLCANO_ARK";

    public VolcanoArkApi(EasyAiVolcanoArkProperties properties) {
        this.properties = properties;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getTimeout() * 1000);
        requestFactory.setReadTimeout(properties.getTimeout() * 1000);

        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("Authorization", "Bearer " + properties.getApiKey())
                .requestFactory(requestFactory)
                .build();
    }

    /**
     * 调用火山方舟聊天接口
     */
    public VolcanoArkChatResponse chatCompletion(VolcanoArkChatRequest request) {
        try {
            return restClient.post()
                    .uri(properties.getBaseUrl())
                    .body(request)
                    .retrieve()
                    // 捕获500错误并封装
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        String errorBody = new String(res.getBody().readAllBytes());
                        log.error("火山方舟服务端错误：{}", errorBody);
                        String requestId = extractRequestId(errorBody);
                        throw AiExceptionUtils.serverError(PLATFORM, requestId, errorBody);
                    })
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        String errorBody = new String(res.getBody().readAllBytes());
                        log.error("火山方舟客户端错误：{}", errorBody);
                        HttpStatus httpStatus = HttpStatus.valueOf(res.getStatusCode().value());
                        if (httpStatus == HttpStatus.UNAUTHORIZED) {
                            // 401认证错误
                            throw AiExceptionUtils.authError(PLATFORM, "API Key无效或已过期");
                        } else if (httpStatus == HttpStatus.BAD_REQUEST) {
                            // 400参数错误
                            throw AiExceptionUtils.paramError(PLATFORM, "请求参数", errorBody);
                        } else {
                            // 其他4xx错误
                            throw new EasyAiException(
                                    "AI_CLIENT_ERROR",
                                    PLATFORM,
                                    httpStatus,
                                    String.format("火山方舟客户端错误：%s", errorBody),
                                    "请求参数或权限异常，请检查配置",
                                    null
                            );
                        }
                    })
                    .body(VolcanoArkChatResponse.class);
        } catch (EasyAiException e) {
            throw e;
        } catch (Exception e) {
            log.error("火山方舟API调用异常", e);
            throw AiExceptionUtils.unknownError(PLATFORM, e);
        }
    }

    /**
     * 从错误信息中提取RequestId（用于排查）
     */
    private String extractRequestId(String errorBody) {
        try {
            // 简单解析JSON，实际可引入Jackson
            if (errorBody.contains("request id")) {
                return errorBody.split("request id:")[1].split(",")[0].trim();
            }
        } catch (Exception e) {
            log.warn("提取RequestId失败", e);
        }
        return "未知";
    }
}
