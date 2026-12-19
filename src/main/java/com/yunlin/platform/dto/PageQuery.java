package com.yunlin.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * page 与 pageSize 给默认值 1 和 10，前端不传也不会报错；子类需加 @EqualsAndHashCode(callSuper = true)。
 */
@Schema(description = "分页查询参数")
@Data
public class PageQuery {

    /** 页码，从 1 开始 */
    @Schema(description = "页码，从 1 开始", example = "1", defaultValue = "1")
    @Min(value = 1, message = "页码不能小于 1")
    private Integer page = 1;

    /** 每页条数 */
    @Schema(description = "每页条数，范围 1~50", example = "10", defaultValue = "10")
    @Min(value = 1, message = "每页至少 1 条")
    @Max(value = 50, message = "每页最多 50 条")
    private Integer pageSize = 10;
}
