package com.yunlin.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 继承 PageQuery。lng 与 lat 要么都传要么都不传，在 Service 里判断，避免只传一个导致算出错位置。
 */
@Schema(description = "门店分页与附近查询参数")
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopQueryDTO extends PageQuery {

    /** 搜索关键字，可空 */
    @Schema(description = "搜索关键此，匹配门店名称或者地址，最多 32 字", example = "烧烤")
    @Size(max = 32, message = "关键字过长")
    private String keyword;

    /** 门店状态，运营端使用 */
    @Schema(description = "门店状态：1上架 0 下架，不传默认 1", example = "1")
    private Integer status;

    /** 当前经度，传了才算附近 */
    @Schema(description = "当前经度，与纬度成对传；只传一个时退化成普通分页", example = "118.175")
    private BigDecimal lng;

    /** 当前纬度，传了才算附近 */
    @Schema(description = "当前纬度，与经度成对传；只传一个时退化成普通分页", example = "39.635")
    private BigDecimal lat;

    /** 半径，单位公里，默认 3 */
    @Schema(description = "查询半径，单位公里，默认是 5，最大 50", example = "5")
    private Integer radius;
}
