package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 关注门店<p>对应表 follow</p>
 */
@Data
@TableName("follow")
public class Follow {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 门店ID */
    private Long shopId;

    /** 关注时间 */
    private LocalDateTime createTime;
}
