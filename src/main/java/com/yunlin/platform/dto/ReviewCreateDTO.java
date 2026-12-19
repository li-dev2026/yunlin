package com.yunlin.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 只有已核销的订单能评价，这条规则在 Service 校验，DTO 不承载业务状态判断。
 */
@Schema(defaultValue = "发布评价请求")
@Data
public class ReviewCreateDTO {

    /** 订单号 */
    @Schema(description = "订单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "订单号不能为空")
    private Long orderId;

    /** 评分 */
    @Schema(description = "评分，1~5", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低 1 分")
    @Max(value = 5, message = "评分最高 5 分")
    private Integer score;

    /** 评价内容 */
    @Schema(description = "评价内容，最多 500 字", requiredMode = Schema.RequiredMode.REQUIRED, example = "味道很好，下次还来")
    @NotBlank(message = "评价内容不能为空")
    @Size(max = 500, message = "评价最多 500 字")
    private String content;
}
