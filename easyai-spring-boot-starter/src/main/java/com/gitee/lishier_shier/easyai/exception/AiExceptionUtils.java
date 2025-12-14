package com.gitee.lishier_shier.easyai.exception;

import org.springframework.http.HttpStatus;

/**
 * 异常工具类
 * @title: AiExceptionUtils
 * @Author LX
 * @Date: 2025/12/13 23:07
 * @Version 1.0
 */
public class AiExceptionUtils {
    // ========== 配置错误（启动时校验） ==========
    public static EasyAiException configError(String platform, String configKey, String reason) {
        String errorCode = "AI_CONFIG_ERROR";
        String message = String.format("[%s] 配置错误：%s → %s", platform, configKey, reason);
        String userTip = "配置参数错误，请检查application.yml中的easy-ai配置";
        return new EasyAiException(errorCode, platform, HttpStatus.BAD_REQUEST, message, userTip, null);
    }

    // ========== 认证错误（API Key无效/缺失） ==========
    public static EasyAiException authError(String platform, String reason) {
        String errorCode = "AI_AUTH_ERROR";
        String message = String.format("[%s] 认证失败：%s", platform, reason);
        String userTip = "API密钥无效/缺失，请检查easy-ai.%s.api-key配置".formatted(platform.toLowerCase());
        return new EasyAiException(errorCode, platform, HttpStatus.UNAUTHORIZED, message, userTip, null);
    }

    // ========== 超时错误 ==========
    public static EasyAiException timeoutError(String platform, int timeout, String model) {
        String errorCode = "AI_TIMEOUT_ERROR";
        String message = String.format("[%s] 请求超时：模型=%s，超时时间=%ds", platform, model, timeout);
        String userTip = "AI接口响应超时，请稍后重试或增大超时配置";
        return new EasyAiException(errorCode, platform, HttpStatus.GATEWAY_TIMEOUT, message, userTip, null);
    }

    // ========== 服务端错误（厂商接口5xx） ==========
    public static EasyAiException serverError(String platform, String requestId, String errorMsg) {
        String errorCode = "AI_SERVER_ERROR";
        String message = String.format("[%s] 厂商服务端错误：RequestId=%s，错误信息=%s", platform, requestId, errorMsg);
        String userTip = "AI服务商内部错误，请联系厂商或稍后重试";
        return new EasyAiException(errorCode, platform, HttpStatus.INTERNAL_SERVER_ERROR, message, userTip, null);
    }

    // ========== 请求参数错误（模型不支持/参数非法） ==========
    public static EasyAiException paramError(String platform, String param, String reason) {
        String errorCode = "AI_PARAM_ERROR";
        String message = String.format("[%s] 请求参数错误：%s → %s", platform, param, reason);
        String userTip = "请求参数非法，请检查模型名称/温度/最大Token等配置";
        return new EasyAiException(errorCode, platform, HttpStatus.BAD_REQUEST, message, userTip, null);
    }

    // ========== 未知错误（兜底） ==========
    public static EasyAiException unknownError(String platform, Throwable cause) {
        String errorCode = "AI_UNKNOWN_ERROR";
        String message = String.format("[%s] 未知错误：%s", platform, cause.getMessage());
        String userTip = "AI调用失败，请查看日志获取详细信息";
        return new EasyAiException(errorCode, platform, HttpStatus.INTERNAL_SERVER_ERROR, message, userTip, cause);
    }
}
