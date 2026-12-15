package com.yunlin.platform.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 继承 PageQuery。lng 与 lat 要么都传要么都不传，在 Service 里判断，避免只传一个导致算出错位置。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopQueryDTO extends PageQuery {

    /** 搜索关键字，可空 */
    @Size(max = 32, message = "关键字过长")
    private String keyword;

    /** 门店状态，运营端使用 */
    private Integer status;

    /** 当前经度，传了才算附近 */
    private BigDecimal lng;

    /** 当前纬度，传了才算附近 */
    private BigDecimal lat;

    /** 半径，单位公里，默认 3 */
    private Integer radius;
}
