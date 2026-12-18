package com.yunlin.platform.service;

import com.yunlin.platform.vo.SignVO;

/**
 * 签到服务
 */
public interface SignService {
    /** 今日签到，写位图并加积分 */
    SignVO sign();

    /** 签到状态：今日是否已签、连续天数、日历 */
    SignVO status();
}
