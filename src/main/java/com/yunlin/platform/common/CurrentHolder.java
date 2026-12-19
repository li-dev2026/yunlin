package com.yunlin.platform.common;

import com.yunlin.platform.exception.UnauthorizedException;

/**
 * 当前登录用户上下文
 * <p>由拦截器在请求进入时写入、请求结束时清理，业务层只读不写。
 * 必须用 remove 清理，否则线程复用会造成串号。</p>
 */
public final class CurrentHolder {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> TOKEN = new ThreadLocal<>();

    private CurrentHolder() {
    }

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /** 当前请求的 token，退出登录时要靠它删 Redis 里的登录态 */
    public static void setToken(String token) {
        TOKEN.set(token);
    }

    public static String getToken() {
        return TOKEN.get();
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static Long requireUserId() {
        Long userId = USER_ID.get();
        if (userId == null) {
            throw new UnauthorizedException("请先登录");
        }
        return userId;
    }

    public static void clear() {
        USER_ID.remove();
        TOKEN.remove();
    }
}
