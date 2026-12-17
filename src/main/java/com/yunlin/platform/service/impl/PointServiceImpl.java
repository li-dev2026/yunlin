package com.yunlin.platform.service.impl;

import com.yunlin.platform.mapper.PointRecordMapper;
import com.yunlin.platform.pojo.PointRecord;
import com.yunlin.platform.service.PointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {

    private final PointRecordMapper pointRecordMapper;
    @Override
    public void add(Long userId, int chargeValue, int type, String remark) {
        PointRecord record = new PointRecord();
        record.setUserId(userId);
        record.setChangeValue(chargeValue);
        record.setType(type);
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        pointRecordMapper.insert(record);
    }

    @Override
    public int total(Long userId) {
        // 以流水汇总为主
        return pointRecordMapper.sumByUser(userId);
    }
}
