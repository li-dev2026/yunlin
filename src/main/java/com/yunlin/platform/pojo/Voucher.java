package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团购券<p>对应表 voucher</p>
 */
@Data
@TableName("voucher")
public class Voucher {

    /** 团购券ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属门店 */
    private Long shopId;

    /** 团购标题 */
    private String title;

    /** 副标题或卖点 */
    private String subTitle;

    /** 原价 */
    private BigDecimal originPrice;

    /** 团购价 */
    private BigDecimal price;

    /** 剩余库存，扣减需带 stock > 0 条件 */
    private Integer stock;

    /** 已售数量，冗余统计 */
    private Integer sold;

    /** 开抢时间 */
    private LocalDateTime beginTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 1上架 0下架 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
