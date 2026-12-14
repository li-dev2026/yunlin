package com.yunlin.platform.constant;

import java.time.Duration;

/**
 * Redis 键前缀与过期时间
 * 命名规则：业务:对象:id。所有键集中在这里，禁止在业务代码里散落字符串。
 */
public class RedisConstants {

    // ------------------登录-------------------
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final Duration LOGIN_CODE_TTL = Duration.ofMinutes(2);
    public static final String LOGIN_LIMIT_KEY = "login:limit:";
    public static final Duration LOGIN_LIMIT_TTL = Duration.ofSeconds(60);
    public static final String LOGIN_TOKEN_KEY = "login:token:";
    public static final Duration LOGIN_TOKEN_TTL = Duration.ofMinutes(30);
    public static final String LOGIN_USER_KEY = "login:user:";
}
