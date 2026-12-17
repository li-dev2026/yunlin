package com.yunlin.platform.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 抢券失败也返回 200 加 state，便于前端统一处理；不要用异常表达“已抢完”这种正常业务分支。
 */
@Data
public class SeckillVO {

    /** 订单号 */
    private String orderId;

    /** CREATED、DUPLICATE、SOLD_OUT、NOT_STARTED */
    private String state;

    /** 给用户看的提示 */
    private String message;

    /** 支付截止时间，超时由延迟队列关单 */
    private LocalDateTime payDeadline;
}
