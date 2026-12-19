package com.yunlin.platform.task;

import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.service.OrderService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

/**
 * 延迟关单消费者：消费 SeckillServiceImpl 投递到 RDelayedQueue 的订单号。
 * <p>Redisson 延迟队列到期后会把消息转到同名 RBlockingQueue，这里阻塞 take 后调用 closeTimeout，
 * closeTimeout 内部用条件更新保证和支付回调并发时只有一方生效，因此重复消费也是幂等的。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutConsumer {

    private final RedissonClient redissonClient;
    private final OrderService orderService;

    private volatile boolean running = true;
    private Thread worker;

    @PostConstruct
    public void start() {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue(RedisConstants.ORDER_DELAY_QUEUE);
        if (queue == null) {
            log.warn("Redisson 阻塞队列不可用，延迟关单消费者未启动");
            return;
        }
        worker = new Thread(() -> {
            while (running) {
                try {
                    String orderIdText = queue.take();
                    if (orderIdText == null || orderIdText.isBlank()) {
                        continue;
                    }
                    boolean closed = orderService.closeTimeout(Long.valueOf(orderIdText));
                    if (closed) {
                        log.info("延迟消息关闭超时订单成功 orderId={}", orderIdText);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    // 单条消息处理失败不能让消费线程退出，后续由兜底扫描任务补偿
                    log.error("处理延迟关单消息失败", e);
                }
            }
        }, "order-timeout-consumer");
        worker.setDaemon(true);
        worker.start();
        log.info("延迟关单消费者已启动，queue={}", RedisConstants.ORDER_DELAY_QUEUE);
    }

    @PreDestroy
    public void stop() {
        running = false;
        if (worker != null) {
            worker.interrupt();
        }
    }
}