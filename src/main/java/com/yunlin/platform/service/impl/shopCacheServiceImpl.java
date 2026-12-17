package com.yunlin.platform.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.yunlin.platform.common.CacheValue;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.pojo.Shop;
import com.yunlin.platform.service.ShopCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
@RequiredArgsConstructor
public class shopCacheServiceImpl implements ShopCacheService {

    /** 本地缓存只留 2 秒：多实例之间短暂不一致，详情页能容忍，用一致性换延迟 */
    private final Cache<Long, Shop> localCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(2, TimeUnit.SECONDS)
            .build();

    /** 逻辑过期后的重建线程：用虚拟线程，重建失败也不占平台线程 */
    private final ExecutorService rebuildPool = Executors.newVirtualThreadPerTaskExecutor();

    private final StringRedisTemplate stringRedisTemplate;
    private final ShopMapper shopMapper;
    private final JsonMapper jsonMapper;

    @Override
    public Shop getShop(Long shopId) {
        return getShop(shopId, true);
    }

    @Override
    public Shop getShop(Long shopId, boolean allowRetry) {
        // 1. 本地缓存
        Shop local = localCache.getIfPresent(shopId);
        if (local != null) {
            return local;
        }

        // 2. 冷缓存
        String cacheKey = RedisConstants.CACHE_SHOP_KEY + shopId;
        String json = stringRedisTemplate.opsForValue().get(cacheKey);
        if (json != null) {
            if (json.isEmpty()) {
                // 空串是防穿透标记：库里确实没有这家店
                return null;
            }
            Shop shop = jsonMapper.readValue(json, Shop.class);
            localCache.put(shopId, shop);
            return shop;
        }

        // 3. 热点键：值里带逻辑过期时间
        String hotKey = RedisConstants.CACHE_HOT_SHOP_KEY + shopId;
        String hotJson = stringRedisTemplate.opsForValue().get(hotKey);
        if (hotJson != null && !hotJson.isEmpty()) {
            CacheValue value = jsonMapper.readValue(hotJson, CacheValue.class);
            Shop shop = value.getData();
            if (value.getExpireTime() != null && value.getExpireTime().isAfter(LocalDateTime.now())) {
                localCache.put(shopId, shop);
                return shop;
            }
            // 已逻辑过期：抢到锁的人异步重建，其他人立刻返回旧值，不用等
            String lockKey = RedisConstants.LOCK_SHOP_KEY + shopId;
            if (Boolean.TRUE.equals(stringRedisTemplate.opsForValue()
                    .setIfAbsent(lockKey, "1", Duration.ofSeconds(10)))) {
                rebuildPool.execute(() -> {
                    try {
                        rebuild(shopId);
                    } finally {
                        stringRedisTemplate.delete(lockKey);
                    }
                });
            }
            return shop;
        }

        // 4. 都没命中：互斥重建，抢不到锁的稍等再查一次，避免所有请求同时打库
        String lockKey = RedisConstants.LOCK_SHOP_KEY + shopId;
        Boolean locked = stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", Duration.ofSeconds(10));
        if (!Boolean.TRUE.equals(locked)) {
            if (!allowRetry) {
                return null;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
            return getShop(shopId, false);
        }
        try {
            Shop shop = shopMapper.selectOnlineById(shopId);
            if (shop == null) {
                // 防穿透：不存在的门店也缓存一个空串，2 分钟
                stringRedisTemplate.opsForValue()
                        .set(cacheKey, "", RedisConstants.CACHE_NULL_TTL);
                return null;
            }
            writeColdCache(shopId, shop);
            localCache.put(shopId, shop);
            return shop;
        } finally {
            stringRedisTemplate.delete(lockKey);
        }
    }

    @Override
    public void evict(Long shopId) {
        localCache.invalidate(shopId);
        // 只删冷缓存，热点键留给预热流程重建，避免活动门店被穿透
        stringRedisTemplate.delete(RedisConstants.CACHE_SHOP_KEY + shopId);
        log.debug("门店缓存已清除 shopId={}", shopId);
    }

    @Override
    public void warmUp(Long shopId, Duration ttl) {

    }

    /** 异步重建热点键：查到就覆盖，查不到就把空串写进冷缓存 */
    private void rebuild(Long shopId) {
        try {
            Shop shop = shopMapper.selectOnlineById(shopId);
            if (shop == null) {
                stringRedisTemplate.opsForValue()
                        .set(RedisConstants.CACHE_SHOP_KEY + shopId, "", RedisConstants.CACHE_NULL_TTL);
                return;
            }
            CacheValue value = new CacheValue(shop, LocalDateTime.now().plus(RedisConstants.CACHE_SHOP_TTL));
            stringRedisTemplate.opsForValue()
                    .set(RedisConstants.CACHE_HOT_SHOP_KEY + shopId, jsonMapper.writeValueAsString(value));
            localCache.put(shopId, shop);
        } catch (Exception e) {
            log.warn("热点门店重建失败 shopId={}", shopId, e);
        }
    }

    /**
     * 写冷缓存：TTL 加随机扰动，避免同一批门店在同一秒集体失效，
     * 那种瞬间的集中回源会把数据库打出一个尖刺。
     */
    private void writeColdCache(Long shopId, Shop shop) {
        long ttl = RedisConstants.CACHE_SHOP_TTL.toSeconds() + ThreadLocalRandom.current().nextLong(0, 300);
        stringRedisTemplate.opsForValue()
                .set(RedisConstants.CACHE_SHOP_KEY + shopId, jsonMapper.writeValueAsString(shop), Duration.ofSeconds(ttl));
    }
}
