package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商家<p>对应表 merchant</p>
 */
@Data
@TableName("merchant")
public class Merchant {

    /** 商家ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商家名称 */
    private String name;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 1合作中 0已停止合作 */
    private Integer status;

    /** 入驻时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
