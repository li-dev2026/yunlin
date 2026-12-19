package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.dto.ReviewCreateDTO;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.*;
import com.yunlin.platform.pojo.*;
import com.yunlin.platform.service.ReviewService;
import com.yunlin.platform.service.ShopCacheService;
import com.yunlin.platform.vo.PageVO;
import com.yunlin.platform.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * ReviewService实现
 * 评价只能来自自己核销的订单，shopId从订单出来，绝不信任前端传进来的门店id
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final VoucherOrderMapper orderMapper;
    private final VoucherMapper voucherMapper;
    private final ShopMapper shopMapper;
    private final UserMapper userMapper;
    private final ShopCacheService shopCacheService;

    /**
     * 新增评价与刷新门店平均分放在同一个事务里，
     * 事务提交后清理门店缓存，详情页下一次访问会读到新的评分。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ReviewCreateDTO dto) {
        Long userId = CurrentHolder.requireUserId();
        VoucherOrder order = orderMapper.selectById(dto.getOrderId());
        if(order == null){
            throw new BusinessException("订单不存在");
        }
        if(!order.getUserId().equals(userId)){
            throw new BusinessException("只能评价自己的订单");
        }
        if (order.getStatus() == null || order.getStatus() != 3) {
            throw new BusinessException("只有已核销的订单可以评价");
        }
        Voucher voucher = voucherMapper.selectById(order.getVoucherId());
        if (voucher == null) {
            throw new BusinessException("团购信息不存在");
        }

        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setUserId(userId);
        // 门店 id 由订单决定，不让前端传
        review.setShopId(voucher.getShopId());
        review.setScore(dto.getScore());
        review.setContent(dto.getContent());
        review.setStatus(1);
        review.setCreateTime(LocalDateTime.now());
        try {
            save(review);
        } catch (DuplicateKeyException e) {
            // uk_order 兜底：一单只能评价一次
            throw new BusinessException("该订单已评价");
        }

        // 评分变了，顺手刷新门店平均分，详情页不用再算一遍
        Long shopId = voucher.getShopId();
        refreshShopRating(shopId);
        // 提交后清门店缓存，避免回滚了缓存却被清掉、或缓存里残留旧评分
        runAfterCommit(() -> shopCacheService.evict(shopId));
    }

    @Override
    public PageVO<ReviewVO> pageByShop(Long shopId, int page, int pageSize) {
        int pageNum = Math.max(page, 1);
        int size = Math.max(1, Math.min(pageSize, 50));
        Page<Review> result = page(new Page<>(pageNum, size),
                Wrappers.<Review>lambdaQuery()
                        .eq(Review::getShopId, shopId)
                        .eq(Review::getStatus, 1)
                        .orderByDesc(Review::getCreateTime));
        List<Review> records = result.getRecords();
        Map<Long, User> userMap = loadUsers(records.stream().map(Review::getUserId).distinct().toList());
        List<ReviewVO> rows = new ArrayList<>(records.size());
        for (Review review : records){
            rows.add( toVO(review, userMap.get(review.getUserId())));
        }
        PageVO<ReviewVO> vo = new PageVO<>();
        vo.setTotal(result.getTotal());
        vo.setPage(result.getCurrent());
        vo.setPageSize(result.getSize());
        vo.setRows(rows);
        return vo;
    }

    @Override
    public List<ReviewVO> latest(Long shopId, int limit) {
        // 给条数加上限，避免调用方传入极大值一次拉出全部评价
        int size = Math.min(Math.max(1, limit), 20);
        List<Review> reviews = reviewMapper.selectLatest(shopId, size);
        Map<Long, User> userMap = loadUsers(reviews.stream().map(Review::getUserId).distinct().toList());
        return reviews.stream().map(r -> toVO(r, userMap.get(r.getUserId()))).toList();
    }

    private Map<Long, User> loadUsers(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        // 一次批量查，别在循环里逐条查库
        return userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }
    private void refreshShopRating(Long shopId) {
        BigDecimal avg = reviewMapper.avgScore(shopId);
        if (avg == null) {
            return;
        }
        shopMapper.update(null, new LambdaUpdateWrapper<Shop>()
                .eq(Shop::getId, shopId)
                .set(Shop::getRating, avg));
    }

    private ReviewVO toVO(Review review, User user) {
        ReviewVO vo = new ReviewVO();
        vo.setId(String.valueOf(review.getId()));
        vo.setScore(review.getScore());
        vo.setContent(review.getContent());
        vo.setSummary(review.getSummary());
        vo.setCreateTime(review.getCreateTime());
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
        }
        return vo;
    }

    private void runAfterCommit(Runnable task) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run();
        }
    }
}
