package com.yunlin.platform.task;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunlin.platform.mapper.VoucherOrderMapper;
import com.yunlin.platform.pojo.VoucherOrder;
import com.yunlin.platform.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 超时关单兜底任务：延迟消息可能因 Redis 抖动或应用重启期间到期而丢失，
 * 每分钟扫描一次超过支付截止时间仍处于待支付状态的订单并关闭。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutScheduler {

    private final VoucherOrderMapper orderMapper;
    private final OrderService orderService;

    @Value("${yunlin.order.pay-timeout-minutes:30}")
    private int payTimeoutMinutes;

    @Scheduled(initialDelay = 60_000, fixedDelay = 60_000)
    public void closeExpiredOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(payTimeoutMinutes);
        List<VoucherOrder> orders = orderMapper.selectList(
                Wrappers.<VoucherOrder>lambdaQuery()
                        .eq(VoucherOrder::getStatus, 1)
                        .le(VoucherOrder::getCreateTime, deadline)
                        .last("LIMIT 200"));
        for (VoucherOrder order : orders) {
            try {
                if (orderService.closeTimeout(order.getId())) {
                    log.info("兜底扫描关闭超时订单 orderId={}", order.getId());
                }
            } catch (Exception e) {
                log.error("兜底关闭超时订单失败 orderId={}", order.getId(), e);
            }
        }
    }
}