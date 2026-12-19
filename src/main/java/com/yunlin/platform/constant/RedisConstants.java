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

    // ---------------- 门店缓存 ----------------
    public static final String CACHE_SHOP_KEY = "cache:shop:";
    public static final String GEO_SHOP_KEY = "geo:shop";
    public static final Duration CACHE_SHOP_TTL = Duration.ofMinutes(30);
    public static final Duration CACHE_NULL_TTL = Duration.ofMinutes(2);
    public static final String CACHE_HOT_SHOP_KEY = "cache:hot:shop:";
    public static final String LOCK_SHOP_KEY = "lock:shop:";

    /* ---------------- 互动 ---------------- */
    public static final String SHOP_FAV_KEY = "shop:fav:";
    public static final String HOT_SHOP_RANK_KEY = "hot:shop:rank";
    public static final String FOLLOW_KEY = "follows:";

    /* ---------------- 秒杀与订单 ---------------- */
    public static final String STOCK_VOUCHER_KEY = "stock:voucher:";
    public static final String SECKILL_ORDER_KEY = "seckill:order:";
    public static final String VOUCHER_CODE_KEY = "voucher:code:";
    public static final String ORDER_DELAY_QUEUE = "queue:order:delay";
    public static final String ORDER_CODE_KEY = "order:code:";

    /* ---------------- 限流 ---------------- */
    public static final String LIMIT_API_KEY = "limit:api:";
    /* ---------------- 签到与统计 ---------------- */
    public static final String SIGN_KEY = "sign:";
    public static final Duration SIGN_TTL = Duration.ofDays(45);
    public static final String PV_SHOP_KEY = "pv:shop:";
    public static final String UV_SHOP_KEY = "uv:shop:";
    public static final String DAU_KEY = "dau:";
    public static final Duration STATS_TTL = Duration.ofDays(60);


    /* ---------------- AI ---------------- */
    public static final String AI_SUMMARY_KEY = "ai:summary:";
    public static final Duration AI_SUMMARY_TTL = Duration.ofDays(7);
}
