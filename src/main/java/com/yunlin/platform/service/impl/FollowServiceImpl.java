package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.mapper.FollowMapper;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.pojo.Follow;
import com.yunlin.platform.pojo.Shop;
import com.yunlin.platform.service.FollowService;
import com.yunlin.platform.vo.ShopCardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.sql.Wrapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * FollowService实现
 * 数据库是真相，Redis Set 是加速读。写的时候是先库后缓存，读到是后先读缓存，中间崩了最多是缓存多一条或者少一条，下次检验会自愈
 */
@Service
@RequiredArgsConstructor
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {

    private final FollowMapper followMapper;
    private final ShopMapper shopMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void follow(Long shopId) {
        Long userId = CurrentHolder.requireUserId();
        String key = RedisConstants.FOLLOW_KEY + userId;

        // 1. 已关注的直接返回，保证接口幂相等，前端连点两下不会报错。
        if(Boolean.TRUE.equals(stringRedisTemplate.opsForSet().isMember(key, String.valueOf(shopId)))){
            return;
        }
        // 先落库： uk_user_shop 冲突说明并发下已经查过了
        Follow follow = new Follow();
        follow.setUserId(userId);
        follow.setShopId(shopId);
        follow.setCreateTime(LocalDateTime.now());
        try{
            followMapper.insert(follow);
        }catch (DuplicateKeyException e){
            stringRedisTemplate.opsForSet().add(key, String.valueOf(shopId));
            return;
        }
        // 落库成功了在 Set， 顺序反了就会出现【缓存说关注了，库里却没有】
        stringRedisTemplate.opsForSet().add(key, String.valueOf(shopId));
    }

    @Override
    public void unfollow(Long shopId) {
        Long userId = CurrentHolder.requireUserId();
        // 先删库：删到行才算真的取关成功，再删缓存。
        int remove = followMapper.delete(Wrappers.<Follow>lambdaQuery()
                .eq(Follow::getUserId, userId)
                .eq(Follow::getShopId, shopId));
        if(remove > 0){
            stringRedisTemplate.opsForSet()
                    .remove(RedisConstants.FOLLOW_KEY + userId, String.valueOf(shopId));
        }
    }

    @Override
    public boolean isFollow(Long shopId) {
        Long userId = CurrentHolder.getUserId();
        if(userId == null){
            // 未登录按照按未关注处理，详情页照常展示
            return false;
        }
        return Boolean.TRUE.equals(stringRedisTemplate.opsForSet()
                .isMember(RedisConstants.FOLLOW_KEY + userId, String.valueOf(shopId)));
    }

    @Override
    public List<ShopCardVO> common(Long otherUserId) {
        Long userId = CurrentHolder.requireUserId();
        if (userId.equals(otherUserId)) {
            return List.of();
        }
        // SINTER 在 Redis 侧求交集，不用把两个用户的关注列表都拉到应用里
        Set<String> ids = stringRedisTemplate.opsForSet().intersect(
                RedisConstants.FOLLOW_KEY + userId,
                RedisConstants.FOLLOW_KEY + otherUserId);
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<Long> shopIds = ids.stream().map(Long::valueOf).toList();
        List<Shop> shops = shopMapper.selectBatchIds(shopIds);
        List<ShopCardVO> list = new ArrayList<>(shops.size());
        for (Shop shop : shops) {
            ShopCardVO vo = new ShopCardVO();
            vo.setId(String.valueOf(shop.getId()));
            vo.setName(shop.getName());
            vo.setCover(shop.getCover());
            vo.setAddress(shop.getAddress());
            vo.setRating(shop.getRating());
            vo.setMonthSales(shop.getMonthSales());
            vo.setFollowed(true);
            list.add(vo);
        }
        return list;
    }
}
