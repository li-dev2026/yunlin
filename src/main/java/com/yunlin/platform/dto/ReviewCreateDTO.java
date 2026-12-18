package com.yunlin.platform.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 只有已核销的订单能评价，这条规则在 Service 校验，DTO 不承载业务状态判断。
 */
@Data
public class ReviewCreateDTO {

    /** 订单号 */
    @NotNull(message = "订单号不能为空")
    private Long orderId;

    /** 评分 */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低 1 分")
    @Max(value = 5, message = "评分最高 5 分")
    private Integer score;

    /** 评价内容 */
    @NotBlank(message = "评价内容不能为空")
    @Size(max = 500, message = "评价最多 500 字")
    private String content;
}
