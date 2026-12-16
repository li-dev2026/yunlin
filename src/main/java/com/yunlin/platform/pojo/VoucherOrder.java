package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 券订单<p>对应表 voucher_order</p>
 */
@Data
@TableName("voucher_order")
public class VoucherOrder {

    /** 订单号，由 RedisIdWorker 生成，非自增 */
    @TableId(type = IdType.INPUT)
    private Long id;

    /** 团购券ID */
    private Long voucherId;

    /** 用户ID */
    private Long userId;

    /** 实付金额 */
    private BigDecimal amount;

    /** 1待支付 2已支付 3已核销 4已关闭 */
    private Integer status;

    /** 下单时间 */
    private LocalDateTime createTime;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 核销时间 */
    private LocalDateTime verifyTime;
}
