package com.yunlin.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 返回给前端到底核销了什么内容
 */
@Data
public class VerifyVO {

    // 订单号
    private String orderId;

    // 门店名称
    private String shopName;

    // 券标题
    private String voucherTitle;

    // 金额
    private BigDecimal amount;

    // 核销时间
    private LocalDateTime verifyTime;

    // 核销人，便于追责
    private String operatorName;
}
