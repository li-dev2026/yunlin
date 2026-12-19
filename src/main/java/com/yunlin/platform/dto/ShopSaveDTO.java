package com.yunlin.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增与修改共用；修改时 id 走路径参数，不放进 DTO，避免前端篡改。
 */
@Schema(description = "新增门店请求")
@Data
public class ShopSaveDTO {

    /** 所属商家 */
    @Schema(description = "所属商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家不能为空")
    private Long merchantId;

    /** 门店名称 */
    @Schema(description = "门店名称，最多 64 字", requiredMode = Schema.RequiredMode.REQUIRED, example = "云邻烧烤店")
    @NotBlank(message = "门店名称不能为空")
    @Size(max = 64, message = "门店名称过长")
    private String name;

    /** 详细地址 */
    @Schema(description = "详细地址，最多 128 字", requiredMode = Schema.RequiredMode.REQUIRED, example = "河北省唐山市路北区建设路100号")
    @NotBlank(message = "地址不能为空")
    @Size(max = 128, message = "地址过长")
    private String address;

    /** 经度 */
    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED, example = "118.180")
    @NotNull(message = "经度不能为空")
    private BigDecimal lng;

    /** 纬度 */
    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED, example = "39.630")
    @NotNull(message = "纬度不能为空")
    private BigDecimal lat;

    /** 门店电话 */
    @Schema(description = "门店电话，最多 20 字", example = "0315-1234567")
    @Size(max = 20, message = "电话过长")
    private String phone;

    /** 营业时间 */
    @Schema(description = "营业时间，最多 32 字", example = "09:00-22:00")
    @Size(max = 32, message = "营业时间过长")
    private String businessHours;
}
