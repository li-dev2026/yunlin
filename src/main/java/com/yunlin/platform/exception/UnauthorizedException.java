package com.yunlin.platform.exception;

/**
 * 未登录访问需要登录的接口时抛出，由全局异常处理器统一返回 HTTP 401。
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}