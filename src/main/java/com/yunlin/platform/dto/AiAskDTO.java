package com.yunlin.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 问题字数上限是为了控成本：提示词越长，单次调用越贵。
 */
@Data
public class AiAskDTO {

    /** 门店ID */
    @NotNull(message = "门店不能为空")
    private Long shopId;

    /** 用户问题 */
    @NotBlank(message = "问题不能为空")
    @Size(max = 200, message = "问题最多 200 字")
    private String question;
}
