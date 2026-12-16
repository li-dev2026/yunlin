package com.yunlin.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * seckillState 是服务端算好的展示态。让前端自己比较时间，会出现时钟不一致导致的按钮错乱。
 */
@Data
public class VoucherVO {

    /** 券ID */
    private String id;

    /** 门店ID */
    private String shopId;

    /** 标题 */
    private String title;

    /** 卖点 */
    private String subTitle;

    /** 原价 */
    private BigDecimal originPrice;

    /** 团购价 */
    private BigDecimal price;

    /** 剩余库存 */
    private Integer stock;

    /** 已售 */
    private Integer sold;

    /** 开抢时间 */
    private LocalDateTime beginTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 1上架 0下架 */
    private Integer status;

    /** 未开始、进行中、已抢完、已结束，前端据此控制按钮 */
    private String seckillState;
}
