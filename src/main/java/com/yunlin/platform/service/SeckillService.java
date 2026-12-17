package com.yunlin.platform.service;

import com.yunlin.platform.vo.SeckillVO;

/**
 * 抢券服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface SeckillService {

    /** 抢券：限流、Lua 预扣、异步落库 */
    SeckillVO seckill(Long voucherId);
}
