package com.yunlin.platform.common;

import com.yunlin.platform.pojo.Shop;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 带逻辑过期时间的缓存值
 * <p>热点门店用「不设 Redis TTL + 值里带过期时间」的方式：物理上永不过期，
 * 逻辑过期后由一个线程异步重建，其他请求立刻拿到旧值，用来消除缓存击穿时的等待。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CacheValue {

    /** 缓存的数据 */
    private Shop data;

    /** 逻辑过期时间，到这个点之后开始异步重建 */
    private LocalDateTime expireTime;
}
