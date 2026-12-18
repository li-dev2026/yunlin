package com.yunlin.platform.service;

import com.yunlin.platform.dto.AiAskDTO;
import com.yunlin.platform.vo.AiAnswerVO;

/**
 * 大模型能力服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface AiService {

    /** 门店评价摘要，带缓存与降级 */
    String summary(Long shopId);

    /** 门店问答，超时降级为兜底文案 */
    AiAnswerVO ask(AiAskDTO dto);
}
