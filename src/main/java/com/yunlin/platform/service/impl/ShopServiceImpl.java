package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.dto.ShopQueryDTO;
import com.yunlin.platform.dto.ShopSaveDTO;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.MerchantMapper;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.pojo.Merchant;
import com.yunlin.platform.pojo.Shop;
import com.yunlin.platform.service.*;
import com.yunlin.platform.vo.HotShopVO;
import com.yunlin.platform.vo.PageVO;
import com.yunlin.platform.vo.ShopCardVO;
import com.yunlin.platform.vo.ShopDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {

    private final ShopCacheService shopCacheService;
    private final VoucherService voucherService;
    private final ReviewService reviewService;
    private final FollowService followService;
    //private final StatsService statsService;
    //private final AiService aiService;
    private final MerchantMapper merchantMapper;
    private final StringRedisTemplate stringRedisTemplate;
    @Override
    public PageVO<ShopCardVO> pageQuery(ShopQueryDTO query) {
        // 初始化页面数据，数据为空就走默认值，避免出错
        int pageNum = query.getPage() == null ? 1 : query.getPage();
        int pageSize = query.getPageSize() == null ? 10 : Math.min(query.getPageSize(), 50);
        String keyword = query.getKeyword();
        Integer status = query.getStatus() == null ? 1 : query.getStatus();

        Page<Shop> page = page(new Page<>(pageNum, pageSize),
                Wrappers.<Shop>lambdaQuery()
                        .eq(Shop::getStatus, status)
                        .and(keyword != null && !keyword.isBlank(),
                                w -> w.like(Shop::getName, keyword).or().like(Shop::getAddress, keyword))
                        .orderByDesc(Shop::getMonthSales)
                        .orderByAsc(Shop::getId));

        List<ShopCardVO> rows = page.getRecords().stream().map(this::toCardVO).toList();
        PageVO<ShopCardVO> vo = new PageVO<>();
        vo.setTotal(page.getTotal());
        vo.setPage(page.getCurrent());
        vo.setPageSize(page.getSize());
        vo.setRows(rows);
        return vo;
    }

    @Override
    public List<ShopCardVO> nearby(ShopQueryDTO query) {
        // 坐标缺一个就不算距离，直接退化成普通列表，免得按 (0,0) 算出非洲的门店
        if (query.getLng() == null || query.getLat() == null) {
            return pageQuery(query).getRows();
        }
        int radius = query.getRadius() == null ? 5 : Math.min(query.getRadius(), 50);
        Circle circle = new Circle(
                new Point(query.getLng().doubleValue(), query.getLat().doubleValue()),
                new Distance(radius, Metrics.KILOMETERS));

        GeoResults<RedisGeoCommands.GeoLocation<String>> results = stringRedisTemplate.opsForGeo()
                .radius(RedisConstants.GEO_SHOP_KEY, circle,
                        RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                                .includeDistance()
                                .sortAscending()
                                .limit(50));

        List<ShopCardVO> list = new ArrayList<>();
        for (GeoResult<RedisGeoCommands.GeoLocation<String>> result : results) {
            Long shopId = Long.valueOf(result.getContent().getName());
            // GEO 里可能残留已下线的门店，回表时用 selectOnlineById 过滤掉
            Shop shop = baseMapper.selectOnlineById(shopId);
            if (shop == null) {
                continue;
            }
            ShopCardVO vo = toCardVO(shop);
            vo.setDistance(result.getDistance() == null ? null : result.getDistance().getValue());
            list.add(vo);
        }
        // GEO 里没数据（比如种子门店还没预热坐标）就退化成普通列表，别让前端拿到空白首页
        if (list.isEmpty()) {
            return pageQuery(query).getRows();
        }
        return list;
    }

    @Override
    public ShopDetailVO detail(Long shopId) {
        Shop shop = shopCacheService.getShop(shopId);
        if (shop == null) {
            throw new BusinessException("门店不存在或已下线");
        }
        ShopDetailVO vo = new ShopDetailVO();
        vo.setId(String.valueOf(shop.getId()));
        vo.setName(shop.getName());
        vo.setCover(shop.getCover());
        vo.setAddress(shop.getAddress());
        vo.setPhone(shop.getPhone());
        vo.setBusinessHours(shop.getBusinessHours());
        vo.setLng(shop.getLng());
        vo.setLat(shop.getLat());
        vo.setRating(shop.getRating());
        vo.setMonthSales(shop.getMonthSales());
        vo.setFollowed(followService.isFollow(shopId));
        //vo.setVouchers(voucherService.listByShop(shopId));
        vo.setReviews(reviewService.latest(shopId, 3));
        //vo.setReviewSummary(aiService.summary(shopId));

        // 每次详情访问都记一笔：PV 自增、热度加一点，登录用户才计 UV
        //statsService.recordVisit(shopId, CurrentHolder.getUserId());
        // 访问量：PV 精确、UV 估算；date 传 null 由 Service 统一按今天算，别在这里拼日期
        /*var stats = statsService.shopStats(shopId, null);
        vo.setPv(stats.getPv() == null ? 0L : stats.getPv());
        vo.setUv(stats.getUv() == null ? 0L : stats.getUv());*/
        return vo;
    }

    @Override
    public List<HotShopVO> hot(int limit) {
        int size = Math.max(1, Math.min(limit, 50));
        Set<ZSetOperations.TypedTuple<String>> tuples = stringRedisTemplate.opsForZSet()
                .reverseRangeWithScores(RedisConstants.HOT_SHOP_RANK_KEY, 0, size - 1);

        // 榜单为空（新环境、Redis 刚清空）时按评分兜底，首页不能开天窗
        if (tuples == null || tuples.isEmpty()) {
            List<Shop> shops = list(Wrappers.<Shop>lambdaQuery()
                    .eq(Shop::getStatus, 1)
                    .orderByDesc(Shop::getRating)
                    .last("LIMIT " + size));
            List<HotShopVO> fallback = new ArrayList<>();
            int rank = 1;
            for (Shop shop : shops) {
                fallback.add(toHotVO(shop, rank++,
                        shop.getRating() == null ? 0d : shop.getRating().doubleValue()));
            }
            return fallback;
        }

        List<HotShopVO> list = new ArrayList<>();
        int rank = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            if (tuple.getValue() == null) {
                continue;
            }
            Shop shop = baseMapper.selectOnlineById(Long.valueOf(tuple.getValue()));
            if (shop == null) {
                continue;
            }
            list.add(toHotVO(shop, rank++, tuple.getScore()));
        }
        return list;
    }

    @Override
    public Long saveShop(ShopSaveDTO dto) {
        Merchant merchant = merchantMapper.selectById(dto.getMerchantId());
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        if (merchant.getStatus() != null && merchant.getStatus() == 0) {
            throw new BusinessException("商家尚未通过审核");
        }
        Shop shop = new Shop();
        shop.setMerchantId(dto.getMerchantId());
        shop.setName(dto.getName());
        shop.setAddress(dto.getAddress());
        shop.setLng(dto.getLng());
        shop.setLat(dto.getLat());
        shop.setPhone(dto.getPhone());
        shop.setBusinessHours(dto.getBusinessHours());
        shop.setRating(BigDecimal.ZERO);
        shop.setMonthSales(0);
        // 新店先待审核，审核通过再改成 1，避免脏数据直接出现在用户端
        shop.setStatus(0);
        shop.setCreateTime(LocalDateTime.now());
        shop.setUpdateTime(LocalDateTime.now());
        save(shop);

        // 坐标必须同步进 GEO，否则附近门店永远搜不到这家店
        stringRedisTemplate.opsForGeo().add(RedisConstants.GEO_SHOP_KEY,
                new Point(dto.getLng().doubleValue(), dto.getLat().doubleValue()),
                String.valueOf(shop.getId()));
        return shop.getId();
    }

    private ShopCardVO toCardVO(Shop shop) {
        ShopCardVO vo = new ShopCardVO();
        vo.setId(String.valueOf(shop.getId()));
        vo.setName(shop.getName());
        vo.setCover(shop.getCover());
        vo.setAddress(shop.getAddress());
        vo.setRating(shop.getRating());
        vo.setMonthSales(shop.getMonthSales());
        //vo.setFollowed(followService.isFollow(shop.getId()));
        return vo;
    }

    private HotShopVO toHotVO(Shop shop, int rank, Double score) {
        HotShopVO vo = new HotShopVO();
        vo.setRank(rank);
        vo.setShopId(String.valueOf(shop.getId()));
        vo.setName(shop.getName());
        vo.setCover(shop.getCover());
        vo.setScore(score);
        return vo;
    }
}
