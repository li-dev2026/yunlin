package com.yunlin.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 券码由下单时生成并写入 voucher:code:{code}，商家端只提交券码，不提交订单号。
 */
@Schema(description = "核销请求")
@Data
public class VerifyDTO {

    /** 券码 */
    @Schema(description = "用户出示的券码，长度 6~32", requiredMode = Schema.RequiredMode.REQUIRED, example = "ABC123456")
    @NotBlank(message = "券码不能为空")
    @Size(min = 6, max = 32, message = "券码长度不合法")
    private String code;
}
