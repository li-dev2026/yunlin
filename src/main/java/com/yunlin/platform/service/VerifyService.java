package com.yunlin.platform.service;

import com.yunlin.platform.vo.VerifyVO;

/**
 * 到店核销服务
 */
public interface VerifyService {

    // 商家核销功能
    VerifyVO verify(String code, Long operatorId);
}
