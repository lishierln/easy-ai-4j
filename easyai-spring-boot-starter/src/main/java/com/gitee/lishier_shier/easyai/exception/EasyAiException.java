package com.gitee.lishier_shier.easyai.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * EasyAI 根异常
 * @title: EasyAiException
 * @Author LX
 * @Date: 2025/12/13 23:06
 * @Version 1.0
 */
@Getter
public class EasyAiException extends RuntimeException {
    // 错误码（便于前端/日志分类）
    private final String errorCode;
    // 平台类型（OPENAI/VOLCANO_ARK）
    private final String platform;
    // HTTP状态码（便于接口返回）
    private final HttpStatus httpStatus;
    // 可展示给用户的提示（非技术细节）
    private final String userTip;

    // 全参构造
    public EasyAiException(String errorCode, String platform, HttpStatus httpStatus, String message, String userTip, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.platform = platform;
        this.httpStatus = httpStatus;
        this.userTip = userTip;
    }

    // 快捷构造（简化使用）
    public static EasyAiException openAiException(String errorCode, String message, String userTip, Throwable cause) {
        return new EasyAiException(errorCode, "OPENAI", HttpStatus.BAD_REQUEST, message, userTip, cause);
    }

    public static EasyAiException volcanoArkException(String errorCode, String message, String userTip, Throwable cause) {
        return new EasyAiException(errorCode, "VOLCANO_ARK", HttpStatus.BAD_REQUEST, message, userTip, cause);
    }
}
