package com.yunlin.platform;

import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.pojo.Shop;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.yunlin.platform.constant.RedisConstants.HOT_SHOP_RANK_KEY;

@SpringBootTest
class YunlinApplicationTests {

    @Test
    void contextLoads() {
    }

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ShopMapper shopMapper;

    // GEO预热门店，方便测试
    @Test
    void loadShopGeo() {
        // 可以只查在线门店
        List<Shop> shopList = shopMapper.selectList(null);
        List<RedisGeoCommands.GeoLocation<String>> locations = new ArrayList<>();
        for (Shop shop : shopList) {
            if (shop.getLng() == null || shop.getLat() == null) {
                continue;
            }
            Point point = new Point(shop.getLng().doubleValue(), shop.getLat().doubleValue());
            locations.add(new RedisGeoCommands.GeoLocation<>(shop.getId().toString(), point));
        }
        stringRedisTemplate.opsForGeo().add(RedisConstants.GEO_SHOP_KEY, locations);
    }

    // 给预热榜单提供一些数据
    @Test
    void hotShopRankPreload() {
        stringRedisTemplate.opsForZSet().add(HOT_SHOP_RANK_KEY, "1", 95.0);
        stringRedisTemplate.opsForZSet().add(HOT_SHOP_RANK_KEY, "2", 92.0);
        stringRedisTemplate.opsForZSet().add(HOT_SHOP_RANK_KEY, "8", 88.0);

    }

    // 可选：单独给某个店铺增加热度分数（业务更新榜单逻辑参考）
    @Test
    void addHotScore() {
        // 店铺id 1，热度 +5
        stringRedisTemplate.opsForZSet().incrementScore(HOT_SHOP_RANK_KEY, "1", 5.0);
    }


}
