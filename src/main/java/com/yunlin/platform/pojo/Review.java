package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价<p>对应表 review</p>
 */
@Data
@TableName("review")
public class Review {

    /** 评价ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private Long orderId;

    /** 用户ID */
    private Long userId;

    /** 门店ID */
    private Long shopId;

    /** 评分 1-5 */
    private Integer score;

    /** 评价内容 */
    private String content;

    /** 大模型生成的一句话摘要 */
    private String summary;

    /** 1正常 0隐藏 */
    private Integer status;

    /** 评价时间 */
    private LocalDateTime createTime;
}
