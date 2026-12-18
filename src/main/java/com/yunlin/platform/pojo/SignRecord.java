package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 签到流水<p>对应表 sign_record</p>
 */
@Data
@TableName("sign_record")
public class SignRecord {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 签到日期 */
    private LocalDate signDate;

    /** 本次获得积分 */
    private Integer points;

    /** 签到时间 */
    private LocalDateTime createTime;
}
