package com.yunlin.platform.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 只有 id，但不要把 id 直接写在方法参数上：一旦以后要加“门店、来源渠道”，改 DTO 比改方法签名影响小。
 */
@Data
public class SeckillDTO {

    /** 团购券ID */
    @NotNull(message = "券ID不能为空")
    private Long voucherId;
}
