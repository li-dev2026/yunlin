package com.yunlin.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 详情页一次返回所有首屏数据，避免前端串行请求三个接口；vouchers 与 reviews 用嵌套 VO，不暴露实体。
 */
@Data
public class ShopDetailVO {

    /** 门店ID */
    private String id;

    /** 门店名称 */
    private String name;

    /** 封面图 */
    private String cover;

    /** 地址 */
    private String address;

    /** 门店电话 */
    private String phone;

    /** 营业时间 */
    private String businessHours;

    /** 经度，前端做地图定位用 */
    private BigDecimal lng;

    /** 纬度 */
    private BigDecimal lat;

    /** 评分 */
    private BigDecimal rating;

    /** 近30天销量 */
    private Integer monthSales;

    /** 是否已关注 */
    private Boolean followed;

    /** 今日浏览量 */
    private Long pv;

    /** 今日访客数，HyperLogLog 估算 */
    private Long uv;

    /** AI 生成的门店评价摘要，可能为空 */
    private String reviewSummary;

    /** 该门店在售团购 */
    //private List<VoucherVO> vouchers;

    /** 最新三条评价 */
    //private List<ReviewVO> reviews;
}
