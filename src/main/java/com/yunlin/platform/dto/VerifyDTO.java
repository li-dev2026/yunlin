package com.yunlin.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 券码由下单时生成并写入 voucher:code:{code}，商家端只提交券码，不提交订单号。
 */
@Data
public class VerifyDTO {

    /** 券码 */
    @NotBlank(message = "券码不能为空")
    @Size(min = 6, max = 32, message = "券码长度不合法")
    private String code;
}
