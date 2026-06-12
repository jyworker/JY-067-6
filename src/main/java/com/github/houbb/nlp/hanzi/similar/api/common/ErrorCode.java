package com.github.houbb.nlp.hanzi.similar.api.common;

public enum ErrorCode {

    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    INVALID_CHARACTER(1001, "无效的汉字字符"),
    PARAM_EMPTY(1002, "参数不能为空"),
    PARAM_INVALID(1003, "参数格式不正确");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
