package com.yunlin.platform.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * 基于 Redis 的全局 ID 生成器
 * <p>结构：时间戳（秒，相对起始时间）左移 32 位，低 32 位放当日自增序列。
 * 优点是有序、趋势递增对索引友好、不依赖数据库；缺点是强依赖系统时钟。</p>
 */
@Component
@RequiredArgsConstructor
public class RedisIdWorker {

    /** 起始时间：2026-01-01 00:00:00 UTC 的秒数 */
    private static final long BEGIN_TIMESTAMP = 1767225600L;

    /** 序列占 32 位 */
    private static final int COUNT_BITS = 32;

    private final StringRedisTemplate stringRedisTemplate;

    public long nextId(String keyPrefix) {
        long now = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);
        // TODO 时钟回拨检查：记录上一次生成的时间戳，now 小于它时直接抛异常，避免重复 ID
        long timestamp = now - BEGIN_TIMESTAMP;
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        long count = stringRedisTemplate.opsForValue().increment("icr:" + keyPrefix + ":" + date);
        return timestamp << COUNT_BITS | count;
    }
}