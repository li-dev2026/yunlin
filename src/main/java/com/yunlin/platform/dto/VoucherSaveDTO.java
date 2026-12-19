package com.yunlin.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * price 不得高于 originPrice、endTime 必须晚于 beginTime，这两条跨字段校验用 @AssertTrue 方法实现，见类尾。
 */
@Schema(description = "新建团购券请求")
@Data
public class VoucherSaveDTO {

    /** 所属门店 */
    @Schema(description = "所属门店ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "门店不能为空")
    private Long shopId;

    /** 团购标题 */
    @Schema(description = "团购标题，最多 64 字", requiredMode = Schema.RequiredMode.REQUIRED, example = "双人烧烤套餐")
    @NotBlank(message = "标题不能为空")
    @Size(max = 64, message = "标题过长")
    private String title;


    /** 副标题或卖点 */
    @Schema(description = "副标题或买点，最多 128 字", example = "含烤串10串+饮品2杯")
    @Size(max = 128, message = "副标题过长")
    private String subTitle;
    /** 原价 */
    @Schema(description = "原价，必须大于 0", requiredMode = Schema.RequiredMode.REQUIRED, example = "128.00")
    @NotNull(message = "原价不能为空")
    @DecimalMin(value = "0.01", message = "原价必须大于 0")
    private BigDecimal originPrice;

    /** 团购价 */
    @Schema(description = "团购价，必须大于 0 且不能高于原价", requiredMode = Schema.RequiredMode.REQUIRED, example = "68.00")
    @NotNull(message = "团购价不能为空")
    @DecimalMin(value = "0.01", message = "团购价必须大于 0")
    private BigDecimal price;

    /** 库存 */
    @Schema(description = "库存，至少是1", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "库存不能为空")
    @Min(value = 1, message = "库存至少为 1")
    private Integer stock;

    /** 开抢时间 */
    @Schema(description = "开抢时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-12-20T10:00:00")
    @NotNull(message = "开抢时间不能为空")
    private LocalDateTime beginTime;

    /** 结束时间 */
    @Schema(description = "结束时间，必须晚于开抢时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-12-31T23:59:59")
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /**
     * 跨字段校验：团购价不能高于原价，结束时间必须晚于开抢时间
     */
    @Schema(hidden = true)
    @AssertTrue(message = "团购价不能高于原价，且结束时间必须晚于开抢时间")
    public boolean isPriceValid() {
        if (originPrice == null || price == null || beginTime == null || endTime == null) {
            return true;
        }
        return price.compareTo(originPrice) <= 0 && endTime.isAfter(beginTime);
    }
}
