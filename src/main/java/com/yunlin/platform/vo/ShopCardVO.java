package com.yunlin.platform.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 列表页只要卡片字段。distance 单独给，是因为 GEO 查询天然带距离，前端要按距离展示。
 */
@Data
public class ShopCardVO {

    /** 门店ID */
    private String id;

    /** 门店名称 */
    private String name;

    /** 封面图 */
    private String cover;

    /** 地址 */
    private String address;

    /** 距离，单位公里；非附近查询时为 null */
    private Double distance;

    /** 评分 */
    private BigDecimal rating;

    /** 近30天销量 */
    private Integer monthSales;

    /** 当前用户是否已关注，未登录为 false */
    private Boolean followed;
}
