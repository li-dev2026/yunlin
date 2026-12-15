package com.yunlin.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增与修改共用；修改时 id 走路径参数，不放进 DTO，避免前端篡改。
 */
@Data
public class ShopSaveDTO {

    /** 所属商家 */
    @NotNull(message = "商家不能为空")
    private Long merchantId;

    /** 门店名称 */
    @NotBlank(message = "门店名称不能为空")
    @Size(max = 64, message = "门店名称过长")
    private String name;

    /** 详细地址 */
    @NotBlank(message = "地址不能为空")
    @Size(max = 128, message = "地址过长")
    private String address;

    /** 经度 */
    @NotNull(message = "经度不能为空")
    private BigDecimal lng;

    /** 纬度 */
    @NotNull(message = "纬度不能为空")
    private BigDecimal lat;

    /** 门店电话 */
    @Size(max = 20, message = "电话过长")
    private String phone;

    /** 营业时间 */
    @Size(max = 32, message = "营业时间过长")
    private String businessHours;
}
