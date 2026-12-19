package com.yunlin.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 只有手机号一个字段，仍单独建 DTO：参数校验注解要落在入参对象上，而不是散在 Controller 方法里。
 */
@Schema(description = "发送验证码请求")
@Data
public class SendCodeDTO {

    /** 手机号 */
    @Schema(description = "手机号，11 位中国大陆手机号", example = "13810000001", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
