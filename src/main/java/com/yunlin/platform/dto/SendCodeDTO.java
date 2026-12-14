package com.yunlin.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 只有手机号一个字段，仍单独建 DTO：参数校验注解要落在入参对象上，而不是散在 Controller 方法里。
 */
@Data
public class SendCodeDTO {

    /** 手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
