package com.yunlin.platform.service.impl;

import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.*;
import com.yunlin.platform.pojo.*;
import com.yunlin.platform.service.VerifyService;
import com.yunlin.platform.vo.VerifyVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerifyServiceImpl implements VerifyService {
    private final VoucherOrderMapper orderMapper;
    private final VerifyRecordMapper verifyRecordMapper;
    private final VoucherMapper voucherMapper;
    private final ShopMapper shopMapper;
    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;
    @Transactional(rollbackFor = Exception.class)
    @Override
    public VerifyVO verify(String code, Long operatorId) {
        // 1. 券码换成订单号，券码只在 Redis 里，过期就真的找不到了
        String orderIdText = stringRedisTemplate.opsForValue()
                .get(RedisConstants.VOUCHER_CODE_KEY + code);
        if (orderIdText == null) {
            throw new BusinessException("券码无效或已过期");
        }
        Long orderId = Long.valueOf(orderIdText);
        VoucherOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("券码对应的订单不存在");
        }

        Voucher voucher = voucherMapper.selectById(order.getVoucherId());
        if (voucher == null) {
            throw new BusinessException("团购信息不存在");
        }
        Shop shop = shopMapper.selectById(voucher.getShopId());
        if (shop == null) {
            throw new BusinessException("门店不存在");
        }

        // 2. 操作人要么是这家店所属商家，要么是平台运营
        User operator = userMapper.selectById(operatorId);
        if (operator == null) {
            throw new BusinessException("操作人不存在");
        }
        boolean platformAdmin = operator.getRole() != null && operator.getRole() == 3;
        boolean sameMerchant = operator.getMerchantId() != null
                && operator.getMerchantId().equals(shop.getMerchantId());
        if (!platformAdmin && !sameMerchant) {
            throw new BusinessException("无权核销其他门店的券");
        }

        // 3. 条件更新推进状态，这一步就是防重复核销的核心
        if (order.getStatus() == null || order.getStatus() != 2) {
            throw new BusinessException("该券已核销或状态不可核销");
        }
        if (orderMapper.markVerified(orderId) == 0) {
            throw new BusinessException("该券已核销或状态不可核销");
        }

        // 4. 写核销流水，uk_order 兜住并发下的重复插入
        LocalDateTime verifyTime = LocalDateTime.now();
        VerifyRecord record = new VerifyRecord();
        record.setOrderId(orderId);
        record.setShopId(shop.getId());
        record.setOperatorId(operatorId);
        record.setVerifyTime(verifyTime);
        record.setCreateTime(verifyTime);
        try {
            verifyRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            // 走到这里说明同一张券被并发核销，状态已经推进过一次，直接当作已核销
            throw new BusinessException("该券已核销");
        }
        // 事务提交成功后再清理券码缓存，避免事务回滚把还能用的券码删掉
        Long finalOrderId = orderId;
        String finalCode = code;
        runAfterCommit(() -> {
            try {
                stringRedisTemplate.delete(RedisConstants.VOUCHER_CODE_KEY + finalCode);
                stringRedisTemplate.delete(RedisConstants.ORDER_CODE_KEY + finalOrderId);
            } catch (Exception e) {
                log.warn("核销后清理券码缓存失败 code={} orderId={}", finalCode, finalOrderId, e);
            }
        });

        VerifyVO vo = new VerifyVO();
        vo.setOrderId(String.valueOf(orderId));
        vo.setShopName(shop.getName());
        vo.setVoucherTitle(voucher.getTitle());
        vo.setAmount(order.getAmount());
        vo.setVerifyTime(verifyTime);
        vo.setOperatorName(operator.getNickname());
        log.info("核销成功 orderId={} shopId={} operator={}", orderId, shop.getId(), operatorId);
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
