package com.yunlin.platform.service;

public interface PointService {

    // 记一笔积分流水
    void add(Long userId, int chargeValue, int type, String remark);

    // 累计积分，以流水汇总为主
    int total(Long userId);
}
