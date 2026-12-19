package com.yunlin.platform.service.impl;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.pojo.Voucher;
import com.yunlin.platform.pojo.VoucherOrder;
import com.yunlin.platform.service.OrderService;
import com.yunlin.platform.service.SeckillService;
import com.yunlin.platform.service.VoucherService;
import com.yunlin.platform.vo.SeckillVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillServiceImpl implements SeckillService {

    // 支付超时时间（分钟）：延迟队列、payDeadline 和兜底关单共用 yml 配置
    @Value("${yunlin.order.pay-timeout-minutes:30}")
    private int payTimeoutMinutes;

    // 单个用户每秒点击最多5次，正常点击不会到达这个数量
    private static final int LIMIT_PER_SECOND = 5;

    private static final DefaultRedisScript<Long> SECKILL_SCRIPT = new DefaultRedisScript<>();

    /** 落库失败回滚 Redis：库存 +1 并移除已抢标记，Lua 保证两条命令原子执行 */
    private static final DefaultRedisScript<Long> ROLLBACK_SCRIPT = new DefaultRedisScript<>();

    static {
        SECKILL_SCRIPT.setLocation(new ClassPathResource("lua/seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
        ROLLBACK_SCRIPT.setLocation(new ClassPathResource("lua/rollback_seckill.lua"));
        ROLLBACK_SCRIPT.setResultType(Long.class);
    }

    private final VoucherService voucherService;
    private final OrderService orderService;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedissonClient redissonClient;
    @Override
    public SeckillVO seckill(Long voucherId) {
        Long userId = CurrentHolder.requireUserId();

        // 1.限流：每秒一个计数键，超了就快速失败，不把请求放进Lua
        String limitKey = RedisConstants.LIMIT_API_KEY + "seckill:" + userId;
        Long count = stringRedisTemplate.opsForValue().increment(limitKey);
        if(count != null && count == 1L){
            stringRedisTemplate.expire(limitKey, Duration.ofSeconds(1));
        }
        if(count != null && count > LIMIT_PER_SECOND){
            return fail("slow", "手速太快了，请稍后重试");
        }
        // 2. 判断活动本身是否可抢：状态、开始时间、结束时间
        Voucher voucher = voucherService.getById(voucherId);
        if (voucher == null || voucher.getStatus() == null || voucher.getStatus() != 1) {
            return fail("off", "该团购已下架");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(voucher.getBeginTime())) {
            return fail("not_start", "活动还没开始");
        }
        if (now.isAfter(voucher.getEndTime())) {
            return fail("ended", "活动已结束");
        }
        // 3. Lua 预扣：库存判断、一人一单判断、扣减在同一个脚本里完成
        Long result = stringRedisTemplate.execute(
                SECKILL_SCRIPT,
                List.of(RedisConstants.STOCK_VOUCHER_KEY + voucherId,
                        RedisConstants.SECKILL_ORDER_KEY + voucherId),
                String.valueOf(userId));
        int code = result == null ? 1 : result.intValue();
        if (code == 1) {
            return fail("sold_out", "已抢完，下次早点来");
        }
        if (code == 2) {
            return fail("repeat", "每人限领一张");
        }
        // 4. 落库。数据库这一步失败必须把 Redis 的预扣还回去，否则库存会凭空少一张
        VoucherOrder order;
        try {
            order = orderService.createOrder(voucherId, userId);
        } catch (BusinessException e) {
            rollbackRedis(voucherId, userId);
            return fail("failed", e.getMessage());
        } catch (Exception e) {
            rollbackRedis(voucherId, userId);
            throw e;
        }

        // 5. 投递延迟消息，30 分钟没支付就自动关单并把库存还回去
        pushDelayMessage(order.getId());

        SeckillVO vo = new SeckillVO();
        vo.setOrderId(String.valueOf(order.getId()));
        vo.setState("success");
        vo.setMessage("抢购成功，请在 " + payTimeoutMinutes + " 分钟内完成支付");
        vo.setPayDeadline(order.getCreateTime().plusMinutes(payTimeoutMinutes));
        return vo;

    }

    /** 失败也返回 200 + state：抢不到是正常业务分支，不该用异常表达 */
    private SeckillVO fail(String state, String message) {
        SeckillVO vo = new SeckillVO();
        vo.setState(state);
        vo.setMessage(message);
        return vo;
    }
    private void rollbackRedis(Long voucherId, Long userId) {
        try {
            // 库存回补与移除用户放在一个 Lua 脚本里，避免只执行成功一半造成库存或资格不一致
            stringRedisTemplate.execute(
                    ROLLBACK_SCRIPT,
                    List.of(RedisConstants.STOCK_VOUCHER_KEY + voucherId,
                            RedisConstants.SECKILL_ORDER_KEY + voucherId),
                    String.valueOf(userId));
        } catch (Exception e) {
            // 回滚 Redis 失败时不能覆盖原始业务异常，记日志由对账任务处理
            log.error("秒杀落库失败后回滚 Redis 失败 voucherId={} userId={}", voucherId, userId, e);
        }
    }

    private void pushDelayMessage(Long orderId) {
        try {
            RBlockingQueue<String> queue = redissonClient.getBlockingQueue(RedisConstants.ORDER_DELAY_QUEUE);
            RDelayedQueue<String> delayedQueue = redissonClient.getDelayedQueue(queue);
            delayedQueue.offer(String.valueOf(orderId), payTimeoutMinutes, TimeUnit.MINUTES);
        } catch (Exception e) {
            // 投递失败不能影响用户已经抢到的结果，记日志后由对账任务兜底
            log.warn("延迟关单消息投递失败 orderId={}", orderId, e);
        }
    }
}
