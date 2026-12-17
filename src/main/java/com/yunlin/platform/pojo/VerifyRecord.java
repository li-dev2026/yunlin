package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 核销流水<p>对应表 verify_record</p>
 */
@Data
@TableName("verify_record")
public class VerifyRecord {

    /** 核销流水ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private Long orderId;

    /** 核销门店 */
    private Long shopId;

    /** 核销操作人，商家账号 */
    private Long operatorId;

    /** 核销时间 */
    private LocalDateTime verifyTime;

    /** 写入时间 */
    private LocalDateTime createTime;
}
