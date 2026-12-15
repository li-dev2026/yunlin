package com.yunlin.platform.service;

import com.yunlin.platform.pojo.Shop;

import java.time.Duration;

/**
 * 门店缓存（两级缓存 + 逻辑过期）服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface ShopCacheService {

    /** 读门店，本地缓存到 Redis 再到库，未命中时互斥重建 */
    Shop getShop(Long shopId);

    Shop getShop(Long shopId, boolean allowRetry);

    /** 删除缓存，后台改店或改团购后调用 */
    void evict(Long shopId);

    /** 预热热点门店，写入逻辑过期结构 */
    void warmUp(Long shopId, Duration ttl);
}