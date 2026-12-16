package com.yunlin.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表要带券名与店名，一次联表查出来，不要在前端循环调详情接口。
 */
@Data
public class OrderVO {

    /** 订单号 */
    private String id;

    /** 券ID */
    private String voucherId;

    /** 券标题 */
    private String voucherTitle;

    /** 门店ID */
    private String shopId;

    /** 门店名称 */
    private String shopName;

    /** 实付金额 */
    private BigDecimal amount;

    /** 1待支付 2已支付 3已核销 4已关闭 */
    private Integer status;

    /** 状态中文描述 */
    private String statusDesc;

    /** 下单时间 */
    private LocalDateTime createTime;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 核销时间 */
    private LocalDateTime verifyTime;
}
