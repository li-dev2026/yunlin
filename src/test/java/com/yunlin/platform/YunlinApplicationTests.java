package com.yunlin.platform;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.mapper.VoucherMapper;
import com.yunlin.platform.pojo.Shop;
import com.yunlin.platform.pojo.Voucher;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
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


    @Autowired
    private VoucherMapper voucherMapper;

    @Test
    void warmVoucherToRedis() {
        List<Voucher> vouchers = voucherMapper.selectList(
                new QueryWrapper<Voucher>().select("id", "stock")
        );

        for (Voucher voucher : vouchers) {
            String stockKey =
                    RedisConstants.STOCK_VOUCHER_KEY + voucher.getId();
            String orderKey =
                    RedisConstants.SECKILL_ORDER_KEY + voucher.getId();

            // 库存重置为数据库 stock
            stringRedisTemplate.opsForValue()
                    .set(stockKey, String.valueOf(voucher.getStock()));

            // 清空已抢用户，方便重复测试
            stringRedisTemplate.delete(orderKey);
        }

        System.out.println("预热完成，数量：" + vouchers.size());
    }

    @Test
    void warmOneVoucher() {
        Long voucherId = 1L;

        Voucher voucher = voucherMapper.selectById(voucherId);
        String stockKey =
                RedisConstants.STOCK_VOUCHER_KEY + voucherId;
        String orderKey =
                RedisConstants.SECKILL_ORDER_KEY + voucherId;

        stringRedisTemplate.opsForValue()
                .set(stockKey, String.valueOf(voucher.getStock()));
        stringRedisTemplate.delete(orderKey);

        System.out.println(
                "voucherId=" + voucherId
                        + ", stock=" + stringRedisTemplate.opsForValue().get(stockKey)
        );
    }


}
