package com.yunlin.platform.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yunlin.platform.pojo.VoucherOrder;
import com.yunlin.platform.vo.OrderVO;
import com.yunlin.platform.vo.PageVO;

public interface OrderService extends IService<VoucherOrder> {
    /** 落库生成订单，幂等由唯一索引兜底 */
    VoucherOrder createOrder(Long voucherId, Long userId);

    /** 模拟支付回调，推进到已支付 */
    void pay(Long orderId);

    /** 我的订单分页 */
    PageVO<OrderVO> pageByUser(Long userId, int page, int pageSize);

    /** 订单详情，只能看自己的 */
    OrderVO detail(Long orderId);

    /** 超时关单并回补库存，延迟队列消费者调用 */
    boolean closeTimeout(Long orderId);

    /** 生成券码并写入 Redis 映射 */
    String issueCode(Long orderId);
}
