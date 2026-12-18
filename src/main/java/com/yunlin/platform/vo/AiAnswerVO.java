package com.yunlin.platform.vo;

import lombok.Data;

/**
 * fromCache 是给自己看的诊断字段，演示时说明“第二次调用没花钱”，很有说服力。
 */
@Data
public class AiAnswerVO {

    /** 门店ID */
    private String shopId;

    /** 问题 */
    private String question;

    /** 模型回答，降级时为兜底文案 */
    private String answer;

    /** 是否命中缓存，便于排查成本 */
    private Boolean fromCache;
}
