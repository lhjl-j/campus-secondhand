package com.example.campussecondhand.common;

/**
 * 业务异常：携带业务码（401 未登录 / 403 无权限 / 400 参数错误 / 404 不存在），
 * 由 GlobalExceptionHandler 统一转成 ApiResponse 输出，避免被兜底成 500。
 */
public class ApiException extends RuntimeException {

    private final int code;

    public ApiException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
