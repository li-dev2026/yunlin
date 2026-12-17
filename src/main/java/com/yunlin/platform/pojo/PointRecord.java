package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分流水<p>对应表 point_record</p>
 */
@Data
@TableName("point_record")
public class PointRecord {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 变动值，增加为正 */
    private Integer changeValue;

    /** 1签到 2消费 3评价 4兑换 */
    private Integer type;

    /** 变动说明 */
    private String remark;

    /** 发生时间 */
    private LocalDateTime createTime;
}
