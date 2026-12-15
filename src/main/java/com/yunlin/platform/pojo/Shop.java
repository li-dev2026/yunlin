package com.yunlin.platform.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 门店：对应表 shop
@Data
@TableName("shop")
public class Shop {

    // 门店ID
    @TableId(type = IdType.AUTO)
    private Long id;

    // 所属商家
    private Long merchantId;

    // 门店名称
    private String name;

    // 详细地址
    private String address;

    // 经度，写入GOE用
    private BigDecimal lng;

    // 维度，写入GEO用
    private BigDecimal lat;

    // 门店电话
    private String phone;

    // 封面图地址
    private String cover;

    // 营业时间,例如 10:00-22:00
    private String businessHours;

    // 评分，1.0-5.0
    private BigDecimal rating;

    // 近30天销量，冗余统计
    private Integer monthSales;

    // 状态： 0 待审核 1 已上线 2 已线下
    private Integer status;

    // 创建时间
    private LocalDateTime createTime;

    // 更新时间
    private LocalDateTime updateTime;

}
